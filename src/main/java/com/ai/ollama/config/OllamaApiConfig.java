package com.ai.ollama.config;

import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OllamaApiConfig {

    @Bean
    public OllamaApi ollamaApi(
            @Value("${spring.ai.ollama.base-url}") String baseUrl,
            RestClient.Builder restClientBuilder,
            OllamaRestClientLoggingInterceptor interceptor
    ) {
        RestClient.Builder builder = restClientBuilder.clone();
        builder.requestInterceptor(interceptor);
        return OllamaApi.builder()
                .baseUrl(baseUrl)
                .restClientBuilder(builder)
                .build();
    }
}
