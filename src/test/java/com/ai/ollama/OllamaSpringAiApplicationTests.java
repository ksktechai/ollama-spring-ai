package com.ai.ollama;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(
        classes = {
                OllamaSpringAiApplication.class,
                OllamaSpringAiApplicationTests.TestConfig.class
        },
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class OllamaSpringAiApplicationTests {

    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private OllamaChatModel chatModel;

    @BeforeEach
    void setUp() {
        ChatResponse response = mock(ChatResponse.class, RETURNS_DEEP_STUBS);
        when(response.getResult().getOutput().getText()).thenReturn("Hello from test");
        when(chatModel.call(any(Prompt.class))).thenReturn(response);
    }

    @Test
    void askEndpointReturnsChatResponse() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/ask?prompt=Hello",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"prompt\":\"Hello\"");
        assertThat(response.getBody()).contains("\"answer\":\"Hello from test\"");
    }

    @Test
    void modelsEndpointReturnsCatalog() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/models",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("qwen2.5:7b");
        assertThat(response.getBody()).contains("sports");
        assertThat(response.getBody()).contains("medical");
        assertThat(response.getBody()).contains("science");
        assertThat(response.getBody()).contains("ai");
    }

    @Test
    void askEndpointRejectsUnknownDomain() {
        assertThatThrownBy(() -> restTemplate.getForEntity(
                "http://localhost:" + port + "/api/ask?prompt=Hello&domain=unknown",
                String.class
        ))
                .isInstanceOf(HttpClientErrorException.BadRequest.class)
                .satisfies(exception -> {
                    HttpClientErrorException httpException = (HttpClientErrorException) exception;
                    String body = httpException.getResponseBodyAsString();
                    String combined = body + " " + httpException.getMessage();
                    assertThat(combined).contains("\"message\"");
                    assertThat(combined).contains("Supported domains");
                    assertThat(combined).contains("sports");
                });
    }

    @Test
    void askEndpointRejectsUnknownModel() {
        assertThatThrownBy(() -> restTemplate.getForEntity(
                "http://localhost:" + port + "/api/ask?prompt=Hello&model=unknown",
                String.class
        ))
                .isInstanceOf(HttpClientErrorException.BadRequest.class)
                .satisfies(exception -> {
                    HttpClientErrorException httpException = (HttpClientErrorException) exception;
                    String body = httpException.getResponseBodyAsString();
                    String combined = body + " " + httpException.getMessage();
                    assertThat(combined).contains("\"message\"");
                    assertThat(combined).contains("Supported models");
                    assertThat(combined).contains("qwen2.5:7b");
                });
    }

    @Configuration
    static class TestConfig {
        @Bean
        OllamaChatModel ollamaChatModel() {
            return mock(OllamaChatModel.class);
        }
    }
}
