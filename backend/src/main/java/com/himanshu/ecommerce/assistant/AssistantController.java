package com.himanshu.ecommerce.assistant;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assistant")
@Tag(name = "AI Assistant")
public class AssistantController {

    private final AssistantService service;

    public AssistantController(AssistantService service) {
        this.service = service;
    }

    @PostMapping("/chat")
    @Operation(summary = "Ask the AI shopping assistant")
    public ChatResponse chat(@RequestBody ChatRequest req) {
        return new ChatResponse(service.chat(req.message()));
    }

    public record ChatRequest(@NotBlank String message) {}
    public record ChatResponse(String reply) {}
}