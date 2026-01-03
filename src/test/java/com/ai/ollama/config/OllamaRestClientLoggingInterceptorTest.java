package com.ai.ollama.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class OllamaRestClientLoggingInterceptorTest {

    @Test
    void logsAndBuffersResponseForOllamaRequests() throws IOException {
        OllamaRestClientLoggingInterceptor interceptor =
                new OllamaRestClientLoggingInterceptor("http://127.0.0.1:11434");

        HttpRequest request = new SimpleHttpRequest(HttpMethod.POST, URI.create("http://127.0.0.1:11434/api/chat"));
        byte[] body = "{\"prompt\":\"hi\"}".getBytes(StandardCharsets.UTF_8);

        ClientHttpResponse response = interceptor.intercept(request, body, executionWithBody("ok"));

        String responseBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
        assertThat(responseBody).isEqualTo("ok");
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getStatusText()).isNotBlank();
        assertThat(response.getHeaders().getContentType()).isEqualTo(MediaType.TEXT_PLAIN);
        response.close();
    }

    @Test
    void skipsLoggingWhenNotOllamaRequest() throws IOException {
        OllamaRestClientLoggingInterceptor interceptor =
                new OllamaRestClientLoggingInterceptor("http://127.0.0.1:11434");

        HttpRequest request = new SimpleHttpRequest(HttpMethod.GET, URI.create("http://example.com/health"));
        byte[] body = new byte[0];

        ClientHttpResponse response = interceptor.intercept(request, body, executionWithBody("pong"));

        String responseBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
        assertThat(responseBody).isEqualTo("pong");
    }

    @Test
    void buffersResponseSoItCanBeReadTwice() throws IOException {
        OllamaRestClientLoggingInterceptor interceptor =
                new OllamaRestClientLoggingInterceptor("http://127.0.0.1:11434");

        HttpRequest request = new SimpleHttpRequest(HttpMethod.POST, URI.create("http://127.0.0.1:11434/api/chat"));
        byte[] body = "hi".getBytes(StandardCharsets.UTF_8);

        ClientHttpResponse response = interceptor.intercept(request, body, executionWithBody("ok"));

        String firstRead = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
        String secondRead = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
        assertThat(firstRead).isEqualTo("ok");
        assertThat(secondRead).isEqualTo("ok");
    }

    private static ClientHttpRequestExecution executionWithBody(String body) {
        return (request, bytes) -> {
            MockClientHttpResponse response =
                    new MockClientHttpResponse(body.getBytes(StandardCharsets.UTF_8), 200);
            response.getHeaders().setContentType(MediaType.TEXT_PLAIN);
            return response;
        };
    }

    private static class SimpleHttpRequest implements HttpRequest {
        private final HttpMethod method;
        private final URI uri;

        private SimpleHttpRequest(HttpMethod method, URI uri) {
            this.method = method;
            this.uri = uri;
        }

        @Override
        public HttpMethod getMethod() {
            return method;
        }

        @Override
        public URI getURI() {
            return uri;
        }

        @Override
        public org.springframework.http.HttpHeaders getHeaders() {
            return new org.springframework.http.HttpHeaders();
        }

        @Override
        public java.util.Map<String, Object> getAttributes() {
            return new java.util.LinkedHashMap<>();
        }
    }
}
