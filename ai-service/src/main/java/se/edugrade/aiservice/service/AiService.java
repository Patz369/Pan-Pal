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
import se.edugrade.aiservice.dto.HomeRecipeDto;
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

    private static final String HOME_SYSTEM_PROMPT = """
            Du ger receptförslag för hemmakök. Utgå från ingredienserna som användaren säger sig ha hemma.
            Följ antal portioner, svarsspråk och kostpreferenser i underlaget. Anpassa ingrediensernas mängder.
            Använd vanliga ingrediensnamn och hushållsmått (t.ex. st, dl, tsk, msk, g eller motsvarande på svarsspråket).
            Ange mängden som ett positivt JSON-tal, t.ex. 0.5. Håll nödvändiga extra ingredienser få.
            Märk varje ingrediens med AT_HOME om användaren har den, REQUIRED_EXTRA om den behöver läggas till,
            eller OPTIONAL_EXTRA om rätten fungerar utan den. Tillagningsstegen ska visa när valfria tillägg kan användas.
            Använd inga artikelnummer, produktlistor, priser, näringsvärden eller allergendeklarationer.
            Skriv namn, instruktioner, ingrediensnamn, enheter och eventuella fel på angivet svarsspråk.
            Svara med ett JSON-objekt med exakt dessa fält. Exemplet visar bara formatet:
            {
              "name": "Tomatpasta",
              "portions": 2,
              "instructions": "1. Koka pastan. 2. Vänd ner de stekta tomaterna.",
              "ingredients": [{"name": "Pasta", "amount": 200, "unit": "g", "source": "AT_HOME"}]
            }
            Om du inte kan ge ett recept, även vid en fråga som inte gäller mat, svara med {"error": "Kort förklaring"}.
            Skriv ingen text utanför JSON-objektet.
            """;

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
        if (request.isStudentMode()) {
            return new ChatResponse(recipeContentParser.toJson(generateHomeRecipe(request)), model);
        }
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

    public HomeRecipeDto generateHomeRecipe(ChatRequest request) {
        int portions = request.getPortions() == null ? 4 : request.getPortions();
        String language = "en".equals(request.getLanguage()) ? "engelska" : "svenska";
        var preferences = request.getPreferences();
        String settings = "Antal portioner: " + portions + "\nSvarsspråk: " + language;
        if (preferences != null && !preferences.isEmpty()) {
            settings += "\nKostpreferenser: " + String.join(", ", preferences);
        }
        List<Message> messages = List.of(
                new SystemMessage(HOME_SYSTEM_PROMPT + "\n" + settings),
                new UserMessage(request.getMessage().trim()));
        checkPromptSize(messages, "Receptunderlaget är för stort för AI-tjänsten.");
        String content = chatClient.prompt().messages(messages).call().content();
        return recipeContentParser.parseHomeRecipe(content, portions);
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
        checkPromptSize(messages, "Avtalslistan och receptunderlaget är tillsammans för stora för AI-tjänsten.");
    }

    private void checkPromptSize(List<Message> messages, String errorDetail) {
        // Katalogen skickas i sin helhet. Ett för stort underlag ska ge ett fel innan modellen anropas.
        long promptBytes = messages.stream().mapToLong(message -> message.getText().getBytes(StandardCharsets.UTF_8).length).sum();
        if (promptBytes > maxPromptBytes) {
            var error = new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, errorDetail);
            error.getBody().setProperty("code", "AI_INPUT_TOO_LARGE");
            throw error;
        }
    }
}
