package se.edugrade.aiservice.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ChatResponse;
import se.edugrade.aiservice.dto.RecipeDto;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private static final String DEFAULT_SYSTEM_PROMPT =
            "Du är en receptgenerator. Svara på svenska med ett recept i taget.";

    private static final String DEFAULT_RECIPE_PROMPT =
            "Svara endast med giltig JSON: en array med exakt ett recept (name, portions, "
                    + "instructions, ingredients med articleNumber, articleName, amount och unit, "
                    + "samt nutritionPerPortion med energyKcal, proteinGrams, carbohydrateGrams, "
                    + "fatGrams och saltGrams).";

    private final ChatClient chatClient;
    private final ChatModel chatModel;
    private final RecipeContentParser recipeContentParser;
    private final RecipeFormatter recipeFormatter;
    private final RecipeValidator recipeValidator;

    @Value("${spring.ai.openai.chat.options.model}")
    private String model;

    @Value("${ai.behavior.resource:classpath:ai-behavior.txt}")
    private Resource behaviorResource;

    @Value("${ai.recipe-behavior.resource:classpath:ai-recipe-behavior.txt}")
    private Resource recipeBehaviorResource;

    @Value("${ai.max-message-length:4000}")
    private int maxMessageLength;

    private String behaviorPrompt = DEFAULT_SYSTEM_PROMPT;

    private String recipeBehaviorPrompt = DEFAULT_RECIPE_PROMPT;

    public AiService(
            ChatModel chatModel,
            RecipeContentParser recipeContentParser,
            RecipeFormatter recipeFormatter,
            RecipeValidator recipeValidator) {
        this.chatModel = chatModel;
        this.chatClient = ChatClient.builder(chatModel).build();
        this.recipeContentParser = recipeContentParser;
        this.recipeFormatter = recipeFormatter;
        this.recipeValidator = recipeValidator;
    }

    @PostConstruct
    void loadBehaviorPrompts() {
        behaviorPrompt = loadPrompt(behaviorResource, DEFAULT_SYSTEM_PROMPT);
        recipeBehaviorPrompt = loadPrompt(recipeBehaviorResource, DEFAULT_RECIPE_PROMPT);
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
            if (maxMessageLength > 0 && context.length() > (maxMessageLength * 3)) {
                context = context.substring(0, maxMessageLength * 3);
            }
            messages.add(new UserMessage("Underlag/kontext (använd bara detta som fakta om det anges):\n" + context));
        }

        // Tjänsten har inget chattminne: ingen historik läses, sparas eller skickas.
        messages.add(new UserMessage(userMessage));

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
     * Ber AI:n att svara med recept-JSON och mappar svaret till typade DTO:er.
     */
    public List<RecipeDto> generateRecipes(ChatRequest request) {
        String userMessage = request.getMessage() == null ? "" : request.getMessage().trim();
        String promptText = userMessage;

        if (request.getContext() != null && !request.getContext().isBlank()) {
            promptText = "Underlag (använd bara dessa produkter):\n"
                    + request.getContext().trim()
                    + "\n\nUppgift:\n"
                    + userMessage;
        }

        String content = chatClient.prompt()
                .system(recipeBehaviorPrompt)
                .user(promptText)
                .call()
                .content();

        List<RecipeDto> recipes = recipeContentParser.parse(content);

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

        return List.of(recipe);
    }

    /**
     * Receptvarianten som frontend anropar. AI-svaret är JSON internt,
     * men frontend får en läsbar text tillbaka.
     */
    public ChatResponse generateRecipesChat(ChatRequest request) {
        try {
            List<RecipeDto> recipes = generateRecipes(request);

            return new ChatResponse(recipeFormatter.format(recipes), model);
        } catch (Exception e) {
            return new ChatResponse("Fel vid generering av recept: " + e.getMessage(), model);
        }
    }
}
