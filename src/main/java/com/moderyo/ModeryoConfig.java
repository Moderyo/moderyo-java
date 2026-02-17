package com.moderyo;

import java.time.Duration;
import java.util.Objects;

/**
 * Configuration for Moderyo client.
 */
public class ModeryoConfig {
    
    private final String apiKey;
    private final String baseUrl;
    private final Duration timeout;
    private final int maxRetries;
    private final Duration retryDelay;
    private final String defaultModel;

    private ModeryoConfig(Builder builder) {
        this.apiKey = Objects.requireNonNull(builder.apiKey, "API key is required");
        this.baseUrl = builder.baseUrl != null ? builder.baseUrl : "https://api.moderyo.com";
        this.timeout = builder.timeout != null ? builder.timeout : Duration.ofSeconds(30);
        this.maxRetries = builder.maxRetries > 0 ? builder.maxRetries : 3;
        this.retryDelay = builder.retryDelay != null ? builder.retryDelay : Duration.ofSeconds(1);
        this.defaultModel = builder.defaultModel != null ? builder.defaultModel : "omni-moderation-latest";
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public Duration getTimeout() {
        return timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public Duration getRetryDelay() {
        return retryDelay;
    }

    public String getDefaultModel() {
        return defaultModel;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static ModeryoConfig fromEnv() {
        String apiKey = System.getenv("MODERYO_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("MODERYO_API_KEY environment variable not set");
        }

        Builder builder = builder().apiKey(apiKey);

        String baseUrl = System.getenv("MODERYO_BASE_URL");
        if (baseUrl != null && !baseUrl.isEmpty()) {
            builder.baseUrl(baseUrl);
        }

        String timeout = System.getenv("MODERYO_TIMEOUT");
        if (timeout != null && !timeout.isEmpty()) {
            builder.timeout(Duration.ofSeconds(Long.parseLong(timeout)));
        }

        return builder.build();
    }

    public static class Builder {
        private String apiKey;
        private String baseUrl;
        private Duration timeout;
        private int maxRetries;
        private Duration retryDelay;
        private String defaultModel;

        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder retryDelay(Duration retryDelay) {
            this.retryDelay = retryDelay;
            return this;
        }

        public Builder defaultModel(String defaultModel) {
            this.defaultModel = defaultModel;
            return this;
        }

        public ModeryoConfig build() {
            return new ModeryoConfig(this);
        }
    }
}
