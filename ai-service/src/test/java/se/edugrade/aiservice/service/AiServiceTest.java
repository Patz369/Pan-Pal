package se.edugrade.aiservice.service;

import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import se.edugrade.aiservice.client.ProductServiceClient;
import se.edugrade.aiservice.controller.AiController;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ProductDto;
import se.edugrade.aiservice.dto.RecipeDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiServiceTest {

    @Test
    void chatCanSelectTheLastProductBeyondThePreviousContextLimit() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class))).thenAnswer(call -> {
            Prompt prompt = call.getArgument(0);
            var hasLast = prompt.getInstructions().stream().map(Message::getText)
                    .anyMatch(text -> text.contains("AVT-0432;Grönsakspuré för storkök;kg"));
            return new ChatResponse(List.of(new Generation(new AssistantMessage(hasLast ? "AVT-0432" : "saknas"))));
        });
        AiService service = new AiService(chatModel, mock(RecipeContentParser.class), mock(RecipeValidator.class));
        ReflectionTestUtils.setField(service, "maxMessageLength", 4000);
        ProductServiceClient products = mock(ProductServiceClient.class);
        when(products.fetchProducts()).thenReturn(IntStream.rangeClosed(1, 432)
                .mapToObj(i -> new ProductDto("Grönsakspuré för storkök", "AVT-%04d".formatted(i),
                        "Färska grönsaker", "kg", BigDecimal.ONE, BigDecimal.TEN))
                .toList());

        ChatRequest request = new ChatRequest();
        request.setMessage("Välj den sista varan");
        assertThat(new AiController(service, products, new ProductFilter()).chat(request).getBody().getResponse()).isEqualTo("AVT-0432");
    }

    @Test
    void oversizedPromptIsRejectedBeforeEitherModelCall() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        AiService service = new AiService(chatModel, mock(RecipeContentParser.class), mock(RecipeValidator.class));
        ChatRequest request = new ChatRequest();
        request.setMessage("Gör en gryta");
        request.setContext("å".repeat(33_000));

        assertThatThrownBy(() -> service.chat(request)).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getBody().getProperties()).containsEntry("code", "AI_INPUT_TOO_LARGE"));
        assertThatThrownBy(() -> service.generateRecipe(request)).isInstanceOfSatisfying(ResponseStatusException.class,
                error -> assertThat(error.getBody().getProperties()).containsEntry("code", "AI_INPUT_TOO_LARGE"));
        verify(chatModel, never()).call(any(Prompt.class));
    }
    @Test
    @DisplayName("chat skickar systemprompt, kontext och användarmeddelande")
    void chat_sendsSystemPromptContextAndUserMessage() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(
                        new Generation(new AssistantMessage("svar"))
                )));

        AiService aiService = new AiService(
                chatModel,
                mock(RecipeContentParser.class),
                mock(RecipeValidator.class)
        );

        ChatRequest request = new ChatRequest();
        request.setMessage("Ge mig ett recept");
        request.setContext("AVT-0001 Nötfärs");

        var response = aiService.chat(request);

        assertThat(response.getResponse()).isEqualTo("svar");

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(promptCaptor.capture());
        List<Message> messages = promptCaptor.getValue().getInstructions();

        assertThat(messages).hasSize(3);
        assertThat(messages).noneMatch(message -> message.getMessageType() == MessageType.ASSISTANT);
        assertThat(messages).extracting(Message::getText)
                .anyMatch(text -> text.contains("AVT-0001 Nötfärs"))
                .contains("Ge mig ett recept");
    }

    @Test
    @DisplayName("chat använder historik när den skickas med")
    void chat_includesHistory() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(
                        new Generation(new AssistantMessage("svar"))
                )));

        AiService aiService = new AiService(
                chatModel,
                mock(RecipeContentParser.class),
                mock(RecipeValidator.class)
        );

        ChatRequest request = new ChatRequest();
        request.setMessage("ny fråga");
        request.setHistory(List.of(
                Map.of("role", "user", "content", "gammal fråga"),
                Map.of("role", "assistant", "content", "gammalt svar")
        ));

        aiService.chat(request);

        ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(promptCaptor.capture());
        List<Message> messages = promptCaptor.getValue().getInstructions();

        assertThat(messages).extracting(Message::getText)
                .contains("gammal fråga", "gammalt svar", "ny fråga");
    }

    @Test
    @DisplayName("generateRecipe parsar och validerar ett enskilt receptobjekt")
    void generateRecipe_parsesSingleRecipeObject() {
        String json = """
                {
                  "name": "Köttfärssås",
                  "portions": 4,
                  "instructions": "1. Fräs löken. 2. Bryn färsen.",
                  "ingredients": [
                    {
                      "articleNumber": "AVT-0001",
                      "articleName": "Nötfärs 10 %, kyld",
                      "amount": 0.5,
                      "unit": "kg"
                    }
                  ]
                }
                """;

        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(
                        new Generation(new AssistantMessage(json))
                )));

        AiService aiService = new AiService(
                chatModel,
                new RecipeContentParser(JsonMapper.builder().build()),
                new RecipeValidator()
        );

        ChatRequest request = new ChatRequest();
        request.setMessage("Ge mig recept");
        request.setContext("AVT-0001 Nötfärs 10 %, kyld");

        RecipeDto recipe = aiService.generateRecipe(request);

        assertThat(recipe.name()).isEqualTo("Köttfärssås");
        assertThat(recipe.ingredients().get(0).articleNumber()).isEqualTo("AVT-0001");
    }

    @Test
    @DisplayName("generateRecipe kastar AI:ns felmeddelande när svaret är ett error-objekt")
    void generateRecipe_errorObject_throwsWithAiMessage() {
        String json = """
                { "error": "Avtalslistan saknas i underlaget." }
                """;

        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(
                        new Generation(new AssistantMessage(json))
                )));

        AiService aiService = new AiService(
                chatModel,
                new RecipeContentParser(JsonMapper.builder().build()),
                new RecipeValidator()
        );

        ChatRequest request = new ChatRequest();
        request.setMessage("Ge mig recept");

        assertThatThrownBy(() -> aiService.generateRecipe(request))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Avtalslistan saknas");
    }
}
