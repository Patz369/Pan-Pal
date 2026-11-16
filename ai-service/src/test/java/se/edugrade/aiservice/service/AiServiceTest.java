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
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.RecipeDto;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiServiceTest {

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
    @DisplayName("generateRecipes parsar och validerar ett enskilt receptobjekt")
    void generateRecipes_parsesSingleRecipeObject() {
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

        List<RecipeDto> recipes = aiService.generateRecipes(request);

        assertThat(recipes).hasSize(1);
        assertThat(recipes.get(0).name()).isEqualTo("Köttfärssås");
        assertThat(recipes.get(0).ingredients().get(0).articleNumber()).isEqualTo("AVT-0001");
    }

    @Test
    @DisplayName("generateRecipes kastar AI:ns felmeddelande när svaret är ett error-objekt")
    void generateRecipes_errorObject_throwsWithAiMessage() {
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

        assertThatThrownBy(() -> aiService.generateRecipes(request))
                .isInstanceOf(RecipeValidationException.class)
                .hasMessageContaining("Avtalslistan saknas");
    }
}
