package com.ai.ollama.service;

import com.ai.ollama.config.ModelCatalogProperties;
import com.ai.ollama.model.ModelCatalogResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Service
public class ModelCatalogService {

    private final ModelCatalogProperties properties;
    private final String defaultModel;

    public ModelCatalogService(
            ModelCatalogProperties properties,
            @Value("${spring.ai.ollama.chat.options.model}") String defaultModel
    ) {
        this.properties = properties;
        this.defaultModel = defaultModel;
    }

    public String resolveModel(String explicitModel, String domain) {
        if (explicitModel != null && !explicitModel.isBlank()) {
            return explicitModel;
        }
        if (domain != null && !domain.isBlank()) {
            String mapped = properties.getDomains().get(domain);
            if (mapped != null && !mapped.isBlank()) {
                return mapped;
            }
        }
        return null;
    }

    public boolean isSupportedModel(String model) {
        if (model == null || model.isBlank()) {
            return false;
        }
        return getCatalog().supportedModels().contains(model);
    }

    public boolean isSupportedDomain(String domain) {
        if (domain == null || domain.isBlank()) {
            return false;
        }
        return properties.getDomains().containsKey(domain);
    }

    public ModelCatalogResponse getCatalog() {
        Map<String, String> domainMap = new LinkedHashMap<>(properties.getDomains());
        Set<String> supported = new LinkedHashSet<>();
        if (defaultModel != null && !defaultModel.isBlank()) {
            supported.add(defaultModel);
        }
        supported.addAll(domainMap.values());
        return new ModelCatalogResponse(defaultModel, domainMap, supported);
    }

    public String supportedModelsMessage() {
        return String.join(", ", getCatalog().supportedModels());
    }

    public String supportedDomainsMessage() {
        return String.join(", ", properties.getDomains().keySet());
    }
}
