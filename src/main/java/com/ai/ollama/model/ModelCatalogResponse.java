package com.ai.ollama.model;

import java.util.Map;
import java.util.Set;

public record ModelCatalogResponse(String defaultModel, Map<String, String> domains, Set<String> supportedModels) {
}
