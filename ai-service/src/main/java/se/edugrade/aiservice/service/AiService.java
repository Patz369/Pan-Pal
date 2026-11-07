package se.edugrade.aiservice.service;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import se.edugrade.aiservice.dto.ChatRequest;
import se.edugrade.aiservice.dto.ChatResponse;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final String DEFAULT_SYSTEM_PROMPT = "Du är en hjälpsam AI-assistent. Svara på svenska.";

    private final ChatClient chatClient;
    private final ChatModel chatModel;

    @Value("${spring.ai.openai.chat.options.model}")
    private String model;

    @Value("${ai.behavior.resource:classpath:ai-behavior.txt}")
    private Resource behaviorResource;

    @Value("${ai.max-history-messages:10}")
    private int maxHistoryMessages;

    @Value("${ai.max-message-length:4000}")
    private int maxMessageLength;

    private String behaviorPrompt = DEFAULT_SYSTEM_PROMPT;

    public AiService(ChatModel chatModel) {
        this.chatModel = chatModel;
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    @PostConstruct
    void loadBehaviorPrompt() {
        if (behaviorResource == null || !behaviorResource.exists()) {
            behaviorPrompt = DEFAULT_SYSTEM_PROMPT;
            return;
        }
        try (InputStream in = behaviorResource.getInputStream()) {
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            behaviorPrompt = text.isBlank() ? DEFAULT_SYSTEM_PROMPT : text;
        } catch (Exception e) {
            behaviorPrompt = DEFAULT_SYSTEM_PROMPT;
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
}
