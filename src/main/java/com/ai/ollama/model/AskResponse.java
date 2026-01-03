package com.ai.ollama.model;

public record AskResponse(String prompt, String answer, String model, String domain) {
}
