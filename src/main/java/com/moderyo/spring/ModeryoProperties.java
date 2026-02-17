package com.moderyo.spring;

import java.time.Duration;

/**
 * Configuration properties for Moderyo SDK.
 * 
 * Spring Boot configuration class. When using Spring Boot, add:
 * 
 * <pre>
 * moderyo:
 *   api-key: ${MODERYO_API_KEY}
 *   base-url: https://api.moderyo.com
 *   timeout: 30s
 *   max-retries: 3
 * </pre>
 */
public class ModeryoProperties {
    
    private String apiKey;
    private String baseUrl = "https://api.moderyo.com";
    private Duration timeout = Duration.ofSeconds(30);
    private int maxRetries = 3;
    private boolean enabled = true;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public void setTimeout(Duration timeout) {
        this.timeout = timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
