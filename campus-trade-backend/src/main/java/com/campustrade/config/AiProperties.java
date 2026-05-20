package com.campustrade.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    private static final int MIN_TIMEOUT_MS = 1000;

    private boolean enabled;

    private String apiUrl;

    private String apiKey;

    private String apiKeyPath;

    private String model;

    private int timeoutMs = 20000;

    private Integer connectTimeoutMs;

    private Integer readTimeoutMs;

    private int retryCount = 1;

    private int retryBackoffMs = 600;

    private int maxTokens = 1200;

    private String logDir = "logs/ai";

    public int resolveConnectTimeoutMs() {
        return normalizeTimeout(connectTimeoutMs != null ? connectTimeoutMs : timeoutMs);
    }

    public int resolveReadTimeoutMs() {
        return normalizeTimeout(readTimeoutMs != null ? readTimeoutMs : timeoutMs);
    }

    public int resolveRetryCount() {
        return Math.max(retryCount, 0);
    }

    public int resolveRetryBackoffMs() {
        return Math.max(retryBackoffMs, 0);
    }

    private int normalizeTimeout(Integer timeout) {
        if (timeout == null) {
            return timeoutMs;
        }
        return Math.max(timeout, MIN_TIMEOUT_MS);
    }
}
