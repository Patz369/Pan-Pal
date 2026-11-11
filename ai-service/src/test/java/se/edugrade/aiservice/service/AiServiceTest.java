package se.edugrade.aiservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiServiceTest {

    @Test
    @DisplayName("chat är stateless och skickar bara systemprompt, kontext och användarmeddelande")
    void chat_isStateless() {
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(
                        new Generation(new AssistantMessage("svar"))
                )));

        AiService aiService = new AiService(
                chatModel,
                mock(RecipeContentParser.class),
                mock(RecipeFormatter.class),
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
    @DisplayName("generateRecipes använder bara det första receptet när AI returnerar flera")
    void generateRecipes_keepsOnlyFirstRecipe() {
        String json = """
                [
                  {
                    "name": "Recept 1",
                    "portions": 4,
                    "instructions": "1. Laga recept 1.",
                    "ingredients": [
                      {
                        "articleNumber": "AVT-0001",
                        "articleName": "Nötfärs 10 %, kyld",
                        "amount": 0.5,
                        "unit": "kg"
                      }
                    ],
                    "nutritionPerPortion": {
                      "energyKcal": 450,
                      "proteinGrams": 32,
                      "carbohydrateGrams": 20,
                      "fatGrams": 25,
                      "saltGrams": 1.2
                    }
                  },
                  {
                    "name": "Recept 2",
                    "portions": 2,
                    "instructions": "1. Laga recept 2.",
                    "ingredients": [
                      {
                        "articleNumber": "AVT-0099",
                        "articleName": "Krossade tomater",
                        "amount": 0.2,
                        "unit": "kg"
                      }
                    ],
                    "nutritionPerPortion": {
                      "energyKcal": 300,
                      "proteinGrams": 10,
                      "carbohydrateGrams": 15,
                      "fatGrams": 12,
                      "saltGrams": 0.8
                    }
                  }
                ]
                """;

        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.getOptions()).thenReturn(ChatOptions.builder().build());
        when(chatModel.call(any(Prompt.class)))
                .thenReturn(new ChatResponse(List.of(
                        new Generation(new AssistantMessage(json))
                )));

        AiService aiService = new AiService(
                chatModel,
                new RecipeContentParser(new ObjectMapper()),
                new RecipeFormatter(),
                new RecipeValidator()
        );

        ChatRequest request = new ChatRequest();
        request.setMessage("Ge mig recept");
        request.setContext("AVT-0001 Nötfärs, AVT-0099 Krossade tomater");

        List<RecipeDto> recipes = aiService.generateRecipes(request);

        assertThat(recipes).hasSize(1);
        assertThat(recipes.get(0).name()).isEqualTo("Recept 1");
    }
}
