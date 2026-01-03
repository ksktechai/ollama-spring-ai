package com.ai.ollama.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AskServiceTest {

    @Mock
    private OllamaChatModel chatModel;

    @InjectMocks
    private AskService askService;

    @Test
    void askReturnsModelText() {
        ChatResponse response = mock(ChatResponse.class, RETURNS_DEEP_STUBS);
        when(response.getResult().getOutput().getText()).thenReturn("unit-answer");
        when(chatModel.call(any(Prompt.class))).thenReturn(response);

        String result = askService.ask("unit-prompt");

        assertThat(result).isEqualTo("unit-answer");
    }

    @Test
    void askUsesExplicitModelWhenProvided() {
        ChatResponse response = mock(ChatResponse.class, RETURNS_DEEP_STUBS);
        when(response.getResult().getOutput().getText()).thenReturn("unit-answer");
        when(chatModel.call(any(Prompt.class))).thenReturn(response);

        String result = askService.ask("unit-prompt", "qwen2.5:7b");

        ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(captor.capture());
        assertThat(result).isEqualTo("unit-answer");
        assertThat(captor.getValue().getOptions()).isNotNull();
        assertThat(captor.getValue().getOptions()).isInstanceOf(OllamaChatOptions.class);
        OllamaChatOptions options = (OllamaChatOptions) captor.getValue().getOptions();
        assertThat(options.getModel()).isEqualTo("qwen2.5:7b");
    }

    @Test
    void askReusesDefaultOptionsWhenAvailable() {
        ChatResponse response = mock(ChatResponse.class, RETURNS_DEEP_STUBS);
        when(response.getResult().getOutput().getText()).thenReturn("unit-answer");
        when(chatModel.call(any(Prompt.class))).thenReturn(response);

        OllamaChatOptions defaults = new OllamaChatOptions();
        defaults.setModel("default-model");
        defaults.setNumCtx(256);
        when(chatModel.getDefaultOptions()).thenReturn(defaults);

        askService.ask("unit-prompt", "override-model");

        ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(captor.capture());
        ChatOptions options = captor.getValue().getOptions();
        assertThat(options).isInstanceOf(OllamaChatOptions.class);
        OllamaChatOptions resolved = (OllamaChatOptions) options;
        assertThat(resolved.getModel()).isEqualTo("override-model");
        assertThat(resolved.getNumCtx()).isEqualTo(256);
    }

    @Test
    void askFallsBackWhenDefaultOptionsNotOllama() {
        ChatResponse response = mock(ChatResponse.class, RETURNS_DEEP_STUBS);
        when(response.getResult().getOutput().getText()).thenReturn("unit-answer");
        when(chatModel.call(any(Prompt.class))).thenReturn(response);

        ChatOptions defaults = mock(ChatOptions.class);
        when(chatModel.getDefaultOptions()).thenReturn(defaults);

        askService.ask("unit-prompt", "fallback-model");

        ArgumentCaptor<Prompt> captor = ArgumentCaptor.forClass(Prompt.class);
        verify(chatModel).call(captor.capture());
        ChatOptions options = captor.getValue().getOptions();
        assertThat(options).isInstanceOf(OllamaChatOptions.class);
        assertThat(((OllamaChatOptions) options).getModel()).isEqualTo("fallback-model");
    }
}
