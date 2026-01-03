package com.ai.ollama.config;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ModelCatalogPropertiesTest {

    @Test
    void storesDomainMappings() {
        ModelCatalogProperties properties = new ModelCatalogProperties();
        Map<String, String> domains = new LinkedHashMap<>();
        domains.put("science", "phi3:mini");

        properties.setDomains(domains);

        assertThat(properties.getDomains()).containsEntry("science", "phi3:mini");
    }
}
