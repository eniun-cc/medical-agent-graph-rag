package com.medical.kg.agent.tool;

import com.medical.kg.service.MedicalGraphService;
import org.springframework.stereotype.Component;

@Component
public class SymptomQATool extends AgentTool {

    private final MedicalGraphService medicalGraphService;

    public SymptomQATool(MedicalGraphService medicalGraphService) {
        this.medicalGraphService = medicalGraphService;
    }

    @Override
    public String execute(String input) {
        MedicalGraphService.ChatResult result = medicalGraphService.chat(input);
        return result.getAnswer();
    }
}
