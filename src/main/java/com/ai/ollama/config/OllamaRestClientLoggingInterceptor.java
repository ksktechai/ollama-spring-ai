package com.ai.ollama.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@Component
public class OllamaRestClientLoggingInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(OllamaRestClientLoggingInterceptor.class);
    private final String baseUrl;

    public OllamaRestClientLoggingInterceptor(
            @Value("${spring.ai.ollama.base-url}") String baseUrl
    ) {
        this.baseUrl = baseUrl;
    }

    @Override
    public ClientHttpResponse intercept(
            HttpRequest request,
            byte[] body,
            ClientHttpRequestExecution execution
    ) throws IOException {
        boolean shouldLog = shouldLog(request.getURI());
        if (shouldLog) {
            String requestBody = new String(body, StandardCharsets.UTF_8);
            logger.info("OLLAMA REQUEST [{} {}] Body: {}", request.getMethod(), request.getURI(), requestBody);
        }
        long start = System.currentTimeMillis();
        ClientHttpResponse response = execution.execute(request, body);
        if (!shouldLog) {
            return response;
        }
        byte[] responseBody = StreamUtils.copyToByteArray(response.getBody());
        long duration = System.currentTimeMillis() - start;
        logger.info(
                "OLLAMA RESPONSE [{}] Time: {} ms Body: {}",
                response.getStatusCode(),
                duration,
                new String(responseBody, StandardCharsets.UTF_8)
        );
        return new BufferingClientHttpResponse(response, responseBody);
    }

    private boolean shouldLog(URI uri) {
        return baseUrl != null && !baseUrl.isBlank() && uri.toString().startsWith(baseUrl);
    }

    private static class BufferingClientHttpResponse implements ClientHttpResponse {
        private final ClientHttpResponse delegate;
        private final byte[] body;

        private BufferingClientHttpResponse(ClientHttpResponse delegate, byte[] body) {
            this.delegate = delegate;
            this.body = body;
        }

        @Override
        public InputStream getBody() {
            return new ByteArrayInputStream(body);
        }

        @Override
        public org.springframework.http.HttpHeaders getHeaders() {
            return delegate.getHeaders();
        }

        @Override
        public org.springframework.http.HttpStatusCode getStatusCode() throws IOException {
            return delegate.getStatusCode();
        }

        @Override
        public String getStatusText() throws IOException {
            return delegate.getStatusText();
        }

        @Override
        public void close() {
            delegate.close();
        }
    }
}
