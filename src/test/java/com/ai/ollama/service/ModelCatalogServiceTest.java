package com.ai.ollama.service;

import com.ai.ollama.config.ModelCatalogProperties;
import com.ai.ollama.model.ModelCatalogResponse;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ModelCatalogServiceTest {

    @Test
    void resolvesExplicitModelFirst() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        String resolved = service.resolveModel("explicit-model", "sports");

        assertThat(resolved).isEqualTo("explicit-model");
    }

    @Test
    void resolvesDomainWhenNoExplicitModel() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        String resolved = service.resolveModel(null, "medical");

        assertThat(resolved).isEqualTo("qwen2.5:14b");
    }

    @Test
    void returnsNullWhenNoModelOrDomainMatch() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        String resolved = service.resolveModel(null, "unknown");

        assertThat(resolved).isNull();
    }

    @Test
    void catalogIncludesDefaultAndDomainModels() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        ModelCatalogResponse catalog = service.getCatalog();

        assertThat(catalog.defaultModel()).isEqualTo("default-model");
        assertThat(catalog.domains()).containsEntry("sports", "llama3.2:3b");
        assertThat(catalog.supportedModels()).contains("default-model", "llama3.2:3b", "qwen2.5:14b");
    }

    @Test
    void supportsModelAndDomainLookup() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        assertThat(service.isSupportedModel("default-model")).isTrue();
        assertThat(service.isSupportedModel("llama3.2:3b")).isTrue();
        assertThat(service.isSupportedModel("unknown")).isFalse();
        assertThat(service.isSupportedModel("")).isFalse();
        assertThat(service.isSupportedModel(null)).isFalse();
        assertThat(service.isSupportedDomain("sports")).isTrue();
        assertThat(service.isSupportedDomain("unknown")).isFalse();
        assertThat(service.isSupportedDomain("")).isFalse();
        assertThat(service.isSupportedDomain(null)).isFalse();
    }

    @Test
    void resolveModelReturnsNullWhenInputsBlank() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        assertThat(service.resolveModel("", "")).isNull();
        assertThat(service.resolveModel("   ", "  ")).isNull();
    }

    @Test
    void supportedMessagesListValues() {
        ModelCatalogService service = new ModelCatalogService(properties(), "default-model");

        assertThat(service.supportedModelsMessage()).contains("default-model");
        assertThat(service.supportedModelsMessage()).contains("llama3.2:3b");
        assertThat(service.supportedDomainsMessage()).contains("sports");
        assertThat(service.supportedDomainsMessage()).contains("medical");
    }

    @Test
    void catalogHandlesBlankDefaultModel() {
        ModelCatalogService service = new ModelCatalogService(properties(), "  ");

        ModelCatalogResponse catalog = service.getCatalog();

        assertThat(catalog.supportedModels()).doesNotContain("  ");
        assertThat(catalog.supportedModels()).contains("llama3.2:3b");
    }

    private static ModelCatalogProperties properties() {
        ModelCatalogProperties properties = new ModelCatalogProperties();
        Map<String, String> domains = new LinkedHashMap<>();
        domains.put("sports", "llama3.2:3b");
        domains.put("medical", "qwen2.5:14b");
        properties.setDomains(domains);
        return properties;
    }
}
