package com.medical.kg.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "deepseek")
@Data
public class DeepSeekConfig {
    private String apiKey;
    private String apiUrl;
    private String model;
    private double temperature;
    private int maxTokens;
    private int connectTimeout;
    private int readTimeout;
}
