package com.medical.kg.service;

import com.medical.kg.config.DeepSeekConfig;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.List;
import java.util.Map;

@Service
public class DeepSeekService {

    private final DeepSeekConfig deepSeekConfig;
    private final RestTemplate restTemplate;

    public DeepSeekService(DeepSeekConfig deepSeekConfig) {
        this.deepSeekConfig = deepSeekConfig;
        this.restTemplate = new RestTemplate();
    }

    /**
     * 调用 DeepSeek API 获取回答
     */
    public String chat(String userMessage) {
        try {
            // 构建请求体
            Map<String, Object> requestBody = Map.of(
                    "model", deepSeekConfig.getModel(),
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是一个专业的医疗知识助手，请基于医学知识回答用户的问题。回答要准确、简洁、易懂。"),
                            Map.of("role", "user", "content", userMessage)
                    ),
                    "temperature", deepSeekConfig.getTemperature(),
                    "max_tokens", deepSeekConfig.getMaxTokens()
            );

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepSeekConfig.getApiKey());
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            ResponseEntity<Map> response = restTemplate.exchange(
                    deepSeekConfig.getApiUrl() + "/v1/chat/completions",
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getBody() != null && response.getBody().containsKey("choices")) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    return (String) message.get("content");
                }
            }
            return "抱歉，我暂时无法回答这个问题。";
        } catch (Exception e) {
            return "抱歉，AI服务暂时不可用，请稍后再试。错误：" + e.getMessage();
        }
    }
}
