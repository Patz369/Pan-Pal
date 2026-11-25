package se.edugrade.aiservice.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.dto.RecipeDto;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private static final String DEFAULT_SYSTEM_PROMPT =
            "Du är en receptassistent. Svara endast med ett JSON-objekt med name, portions, "
                    + "instructions och ingredients (articleNumber, articleName, amount, unit), "
                    + "eller { \"error\": \"förklaring\" }.";

    private final ChatClient chatClient;
    private final ChatModel chatModel;
    private final RecipeContentParser recipeContentParser;
    private final RecipeValidator recipeValidator;

    @Value("${spring.ai.openai.chat.options.model}")
    private String model;

    @Value("${ai.behavior.resource:classpath:ai-behavior.txt}")
    private Resource behaviorResource;

    @Value("${ai.max-history-messages:10}")
    private int maxHistoryMessages;

    @Value("${ai.max-message-length:4000}")
    private int maxMessageLength;

    @Value("${ai.max-prompt-bytes:64000}")
    private int maxPromptBytes = 64_000;

    private String behaviorPrompt = DEFAULT_SYSTEM_PROMPT;

    public AiService(
            ChatModel chatModel,
            RecipeContentParser recipeContentParser,
            RecipeValidator recipeValidator) {
        this.chatModel = chatModel;
        this.chatClient = ChatClient.builder(chatModel).build();
        this.recipeContentParser = recipeContentParser;
        this.recipeValidator = recipeValidator;
    }

    @PostConstruct
    void loadBehaviorPrompt() {
        behaviorPrompt = loadPrompt(behaviorResource, DEFAULT_SYSTEM_PROMPT);
    }

    private String loadPrompt(Resource resource, String fallback) {
        if (resource == null || !resource.exists()) {
            return fallback;
        }
        try (InputStream in = resource.getInputStream()) {
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            return text.isBlank() ? fallback : text;
        } catch (Exception e) {
            return fallback;
        }
    }

    public ChatResponse chat(ChatRequest request) {
        String userMessage = request.getMessage() == null ? "" : request.getMessage();
        if (maxMessageLength > 0 && userMessage.length() > maxMessageLength) {
            userMessage = userMessage.substring(0, maxMessageLength);
        }

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(behaviorPrompt));

        if (request.getContext() != null && !request.getContext().isBlank()) {
            String context = request.getContext().trim();
            messages.add(new UserMessage("Underlag/kontext (använd bara detta som fakta om det anges):\n" + context));
        }

        int historyLimit = maxHistoryMessages > 0 ? maxHistoryMessages : 10;
        if (request.getHistory() != null) {
            request.getHistory().stream()
                    .filter(m -> m != null && m.get("content") != null && !m.get("content").toString().isBlank())
                    .limit(historyLimit)
                    .forEach(m -> {
                        String role = m.get("role");
                        String content = m.get("content").toString();
                        if (maxMessageLength > 0 && content.length() > maxMessageLength) {
                            content = content.substring(0, maxMessageLength);
                        }
                        if ("assistant".equals(role)) {
                            messages.add(new AssistantMessage(content));
                        } else {
                            messages.add(new UserMessage(content));
                        }
                    });
        }

        messages.add(new UserMessage(userMessage));
        checkPromptSize(messages);

        try {
            String content = chatClient.prompt()
                    .messages(messages)
                    .call()
                    .content();

            if (content == null || content.isBlank()) {
                content = "Inget svar från modellen.";
            }
            return new ChatResponse(content, model);
        } catch (Exception e) {
            return new ChatResponse("Fel vid anslutning till AI: " + e.getMessage(), model);
        }
    }

    /**
     * Ber AI:n om ett recept som JSON och returnerar det validerat.
     * Svaret följer docs/contracts: ett (1) Recipe, ingen lista.
     */
    public RecipeDto generateRecipe(ChatRequest request) {
        String userMessage = request.getMessage() == null ? "" : request.getMessage().trim();
        String promptText = userMessage;

        if (request.getContext() != null && !request.getContext().isBlank()) {
            promptText = "Underlag (använd bara dessa produkter):\n"
                    + request.getContext().trim()
                    + "\n\nUppgift:\n"
                    + userMessage;
        }

        List<Message> messages = List.of(new SystemMessage(behaviorPrompt), new UserMessage(promptText));
        checkPromptSize(messages);
        String content = chatClient.prompt()
                .messages(messages)
                .call()
                .content();

        List<RecipeDto> recipes;
        try {
            recipes = recipeContentParser.parse(content);
        } catch (IllegalArgumentException exception) {
            throw new RecipeValidationException(exception.getMessage());
        }

        if (recipes.isEmpty()) {
            throw new RecipeValidationException("AI returnerade inget recept");
        }

        // Affären ska visa ett recept per svar. Om modellen ändå returnerar flera
        // används endast det första.
        if (recipes.size() > 1) {
            log.warn("AI returnerade {} recept; endast det första används.", recipes.size());
            recipes = List.of(recipes.get(0));
        }

        RecipeDto recipe = recipes.get(0);
        recipeValidator.validate(recipe);

        return recipe;
    }

    private void checkPromptSize(List<Message> messages) {
        // Katalogen skickas i sin helhet. Ett för stort underlag ska ge ett fel innan modellen anropas.
        long promptBytes = messages.stream().mapToLong(message -> message.getText().getBytes(StandardCharsets.UTF_8).length).sum();
        if (promptBytes > maxPromptBytes) {
            var error = new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Avtalslistan och receptunderlaget är tillsammans för stora för AI-tjänsten.");
            error.getBody().setProperty("code", "AI_INPUT_TOO_LARGE");
            throw error;
        }
    }
}
