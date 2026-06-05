package com.medical.kg.controller;

import com.medical.kg.domain.dto.ChatRequest;
import com.medical.kg.domain.dto.ChatResponse;
import com.medical.kg.service.IntentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/kg")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class ChatController {

    private final IntentService intentService;

    public ChatController(IntentService intentService) {
        this.intentService = intentService;
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return intentService.processChat(request);
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
