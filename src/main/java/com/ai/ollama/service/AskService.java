package com.ai.ollama.service;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

@Service
public class AskService {

    private final OllamaChatModel chatModel;

    public AskService(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public String ask(String prompt) {
        return ask(prompt, null);
    }

    public String ask(String prompt, String model) {
        Prompt request = model != null && !model.isBlank()
                ? new Prompt(prompt, buildOptions(model))
                : new Prompt(prompt);
        ChatResponse response = chatModel.call(request);
        return response.getResult().getOutput().getText();
    }

    private ChatOptions buildOptions(String model) {
        ChatOptions defaultOptions = chatModel.getDefaultOptions();
        if (defaultOptions instanceof OllamaChatOptions ollamaOptions) {
            OllamaChatOptions copy = ollamaOptions.copy();
            copy.setModel(model);
            return copy;
        }
        OllamaChatOptions fallback = new OllamaChatOptions();
        fallback.setModel(model);
        return fallback;
    }
}
