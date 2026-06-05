package com.medical.kg.domain.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ChatResponse {
    private String answer;
    private boolean success;
    private String source;
    private String sessionId;
    private List<String> entities;
    private List<String> toolsUsed;
    private String safetyLevel;
    private List<Map<String, Object>> evidence;
}
