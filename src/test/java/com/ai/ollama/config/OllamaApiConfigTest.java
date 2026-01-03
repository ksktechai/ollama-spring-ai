package com.ai.ollama.config;

import org.junit.jupiter.api.Test;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

class OllamaApiConfigTest {

    @Test
    void buildsOllamaApiWithInterceptor() {
        OllamaApiConfig config = new OllamaApiConfig();
        OllamaRestClientLoggingInterceptor interceptor =
                new OllamaRestClientLoggingInterceptor("http://127.0.0.1:11434");
        RestClient.Builder builder = RestClient.builder();

        OllamaApi api = config.ollamaApi("http://127.0.0.1:11434", builder, interceptor);

        assertThat(api).isNotNull();
    }
}
