package com.student.common.ai.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.localai.LocalAiChatModel;
import dev.langchain4j.model.localai.LocalAiStreamingChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Data
@Configuration
@ConfigurationProperties(prefix = "student.ai")
public class LangChainConfig {

    private AiProvider provider = AiProvider.DEEPSEEK;
    private DeepSeekConfig deepseek = new DeepSeekConfig();
    private OpenAiConfig openai = new OpenAiConfig();
    private OllamaConfig ollama = new OllamaConfig();

    @Data
    public static class DeepSeekConfig {
        private String apiKey = "sk-your-deepseek-api-key";
        private String baseUrl = "https://api.deepseek.com";
        private String modelName = "deepseek-chat";
        private double temperature = 0.7;
        private int maxTokens = 4096;
    }

    @Data
    public static class OpenAiConfig {
        private String apiKey = "sk-your-openai-api-key";
        private String baseUrl = "https://api.openai.com";
        private String modelName = "gpt-4o-mini";
        private double temperature = 0.7;
        private int maxTokens = 4096;
    }

    @Data
    public static class OllamaConfig {
        private String baseUrl = "http://localhost:11434";
        private String modelName = "qwen2.5:7b";
    }

    public enum AiProvider {
        DEEPSEEK, OPENAI, OLLAMA
    }

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return switch (provider) {
            case DEEPSEEK -> OpenAiChatModel.builder()
                    .apiKey(deepseek.apiKey)
                    .baseUrl(deepseek.baseUrl)
                    .modelName(deepseek.modelName)
                    .temperature(deepseek.temperature)
                    .maxTokens(deepseek.maxTokens)
                    .timeout(Duration.ofSeconds(60))
                    .build();
            case OPENAI -> OpenAiChatModel.builder()
                    .apiKey(openai.apiKey)
                    .baseUrl(openai.baseUrl)
                    .modelName(openai.modelName)
                    .temperature(openai.temperature)
                    .maxTokens(openai.maxTokens)
                    .timeout(Duration.ofSeconds(60))
                    .build();
            case OLLAMA -> LocalAiChatModel.builder()
                    .baseUrl(ollama.baseUrl)
                    .modelName(ollama.modelName)
                    .temperature(0.7)
                    .timeout(Duration.ofSeconds(120))
                    .build();
        };
    }

    @Bean
    public StreamingChatLanguageModel streamingChatLanguageModel() {
        return switch (provider) {
            case DEEPSEEK -> OpenAiStreamingChatModel.builder()
                    .apiKey(deepseek.apiKey)
                    .baseUrl(deepseek.baseUrl)
                    .modelName(deepseek.modelName)
                    .temperature(deepseek.temperature)
                    .timeout(Duration.ofSeconds(60))
                    .build();
            case OPENAI -> OpenAiStreamingChatModel.builder()
                    .apiKey(openai.apiKey)
                    .baseUrl(openai.baseUrl)
                    .modelName(openai.modelName)
                    .temperature(openai.temperature)
                    .timeout(Duration.ofSeconds(60))
                    .build();
            case OLLAMA -> LocalAiStreamingChatModel.builder()
                    .baseUrl(ollama.baseUrl)
                    .modelName(ollama.modelName)
                    .temperature(0.7)
                    .timeout(Duration.ofSeconds(120))
                    .build();
        };
    }
}
