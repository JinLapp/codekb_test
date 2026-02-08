package dev.janmax.codekb;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(ChatModel chatModel) {
        // ChatModel wird vom spring-ai-starter-model-openai auto-konfiguriert
        return ChatClient.builder(chatModel).build();
    }
}
