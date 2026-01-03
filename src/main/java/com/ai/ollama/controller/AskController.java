package com.ai.ollama.controller;

import com.ai.ollama.model.AskResponse;
import com.ai.ollama.model.ModelCatalogResponse;
import com.ai.ollama.service.AskService;
import com.ai.ollama.service.ModelCatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AskController {

    private final AskService askService;
    private final ModelCatalogService modelCatalogService;

    public AskController(AskService askService, ModelCatalogService modelCatalogService) {
        this.askService = askService;
        this.modelCatalogService = modelCatalogService;
    }

    @GetMapping("/ask")
    public AskResponse ask(
            @RequestParam("prompt") String prompt,
            @RequestParam(value = "model", required = false) String model,
            @RequestParam(value = "domain", required = false) String domain
    ) {
        if (model != null && !model.isBlank() && !modelCatalogService.isSupportedModel(model)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported model. Supported models: " + modelCatalogService.supportedModelsMessage()
            );
        }
        if (domain != null && !domain.isBlank() && !modelCatalogService.isSupportedDomain(domain)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unsupported domain. Supported domains: " + modelCatalogService.supportedDomainsMessage()
            );
        }
        String resolvedModel = modelCatalogService.resolveModel(model, domain);
        String answer = askService.ask(prompt, resolvedModel);
        return new AskResponse(prompt, answer, resolvedModel, domain);
    }

    @GetMapping("/models")
    public ModelCatalogResponse models() {
        return modelCatalogService.getCatalog();
    }
}
