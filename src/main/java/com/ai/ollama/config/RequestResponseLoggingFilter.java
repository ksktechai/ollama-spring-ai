package com.ai.ollama.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class RequestResponseLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);
    private static final int MAX_PAYLOAD_BYTES = 10 * 1024 * 1024;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        ContentCachingRequestWrapper reqWrapper = new ContentCachingRequestWrapper(request, MAX_PAYLOAD_BYTES);
        ContentCachingResponseWrapper respWrapper = new ContentCachingResponseWrapper(response);

        logger.info(
                "API INCOMING [{} {}] query={} params={}",
                request.getMethod(),
                request.getRequestURI(),
                decodeQueryString(request.getQueryString()),
                formatParams(request)
        );

        long startTime = System.currentTimeMillis();
        try {
            filterChain.doFilter(reqWrapper, respWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            String requestBody = new String(reqWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
            logger.info("API REQUEST [{} {}] Body: {}", request.getMethod(), request.getRequestURI(), requestBody);

            String responseBody = new String(respWrapper.getContentAsByteArray(), StandardCharsets.UTF_8);
            logger.info(
                    "API RESPONSE [{} {}] Status: {} Time: {} ms Body: {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration,
                    responseBody
            );

            respWrapper.copyBodyToResponse();
        }
    }

    private String decodeQueryString(String query) {
        if (query == null) {
            return "";
        }
        return URLDecoder.decode(query, StandardCharsets.UTF_8);
    }

    private String formatParams(HttpServletRequest request) {
        Map<String, String[]> params = request.getParameterMap();
        if (params.isEmpty()) {
            return "{}";
        }

        return params.entrySet().stream()
                .map(e -> e.getKey() + "=" + String.join(",", e.getValue()))
                .collect(Collectors.joining(", ", "{", "}"));
    }
}
