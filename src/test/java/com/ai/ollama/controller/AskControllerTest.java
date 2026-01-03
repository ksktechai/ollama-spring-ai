package com.ai.ollama.controller;

import com.ai.ollama.service.AskService;
import com.ai.ollama.service.ModelCatalogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AskControllerTest {

    @Mock
    private AskService askService;

    @Mock
    private ModelCatalogService modelCatalogService;

    @Test
    void askDelegatesToService() {
        AskController controller = new AskController(askService, modelCatalogService);
        when(modelCatalogService.isSupportedModel("qwen2.5:7b")).thenReturn(true);
        when(modelCatalogService.isSupportedDomain("ai")).thenReturn(true);
        when(modelCatalogService.resolveModel("qwen2.5:7b", "ai")).thenReturn("qwen2.5:7b");
        when(askService.ask("hi", "qwen2.5:7b")).thenReturn("reply");

        com.ai.ollama.model.AskResponse response = controller.ask("hi", "qwen2.5:7b", "ai");

        assertThat(response.answer()).isEqualTo("reply");
        assertThat(response.model()).isEqualTo("qwen2.5:7b");
        assertThat(response.domain()).isEqualTo("ai");
        verify(modelCatalogService).resolveModel("qwen2.5:7b", "ai");
        verify(askService).ask("hi", "qwen2.5:7b");
    }
}
