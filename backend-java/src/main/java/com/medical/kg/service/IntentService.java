package com.medical.kg.service;

import com.medical.kg.domain.dto.ChatRequest;
import com.medical.kg.domain.dto.ChatResponse;
import org.springframework.stereotype.Service;

@Service
public class IntentService {

    private final MedicalGraphService medicalGraphService;

    public IntentService(MedicalGraphService medicalGraphService) {
        this.medicalGraphService = medicalGraphService;
    }

    /**
     * 处理用户聊天请求
     */
    public ChatResponse processChat(ChatRequest request) {
        MedicalGraphService.ChatResult result = medicalGraphService.chat(request.getQuestion());

        return ChatResponse.builder()
                .answer(result.getAnswer())
                .success(result.isSuccess())
                .source(result.getSource())
                .build();
    }
}
