package com.elearning.config;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnthropicConfig {

    //@Value("${anthropic.api.key:}")
    private String apiKey ="1234567889990";

    @Bean
    public AnthropicClient anthropicClient() {
        if (apiKey != null && !apiKey.isBlank()) {
            return AnthropicOkHttpClient.builder().apiKey(apiKey).build();
        }
        return AnthropicOkHttpClient.fromEnv();
    }
}
