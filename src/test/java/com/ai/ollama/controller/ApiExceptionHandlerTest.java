package com.ai.ollama.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    @Test
    void handlesResponseStatusWithReason() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        ResponseStatusException exception = new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported model. Supported models: qwen2.5:7b"
        );

        ResponseEntity<ApiExceptionHandler.ErrorResponse> response =
                handler.handleResponseStatus(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).contains("Supported models");
    }

    @Test
    void handlesResponseStatusWithoutReason() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST);

        ResponseEntity<ApiExceptionHandler.ErrorResponse> response =
                handler.handleResponseStatus(exception);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("Request failed");
    }
}
