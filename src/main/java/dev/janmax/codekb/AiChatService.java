package dev.janmax.codekb;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {

    private final ChatClient chatClient;

    public AiChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String answerFromContext(String question, String context) {
        String prompt = """
            You are a senior software engineer.
            Answer the user's question using ONLY the provided code context.
            If the context is insufficient, say what is missing and where to look.
            Provide a short answer first, then bullets, then cite which files/line ranges you used.

            USER QUESTION:
            %s

            CODE CONTEXT:
            %s
            """.formatted(question, context);

        // ChatClient Fluent API
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}
