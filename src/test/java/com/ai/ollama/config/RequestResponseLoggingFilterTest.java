package com.ai.ollama.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class RequestResponseLoggingFilterTest {

    @Test
    void logsAndCopiesResponseBody() throws ServletException, IOException {
        RequestResponseLoggingFilter filter = new RequestResponseLoggingFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/ask");
        request.setQueryString("prompt=Hello");
        request.setParameter("prompt", "Hello");
        request.setContent("body".getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, resp) -> {
            resp.setContentType("application/json");
            resp.getWriter().write("{\"ok\":true}");
        };

        filter.doFilter(request, response, chain);

        assertThat(response.getContentAsString()).contains("\"ok\":true");
    }

    @Test
    void handlesEmptyQueryAndParams() throws ServletException, IOException {
        RequestResponseLoggingFilter filter = new RequestResponseLoggingFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/models");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain chain = (req, resp) -> resp.getWriter().write("[]");

        filter.doFilter(request, response, chain);

        assertThat(response.getContentAsString()).isEqualTo("[]");
    }
}
