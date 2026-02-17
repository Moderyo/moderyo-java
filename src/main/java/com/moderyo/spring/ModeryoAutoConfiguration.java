package com.moderyo.spring;

import com.moderyo.ModeryoClient;
import com.moderyo.ModeryoConfig;

/**
 * Auto-configuration for Moderyo SDK in Spring Boot.
 * 
 * This class provides auto-configuration when Spring Boot is on the classpath.
 * Add to your application:
 * 
 * <pre>
 * import org.springframework.context.annotation.Bean;
 * import org.springframework.context.annotation.Configuration;
 * import org.springframework.boot.context.properties.ConfigurationProperties;
 * 
 * @Configuration
 * @EnableModeryo
 * public class ModeryoAutoConfiguration {
 *     
 *     @Bean
 *     @ConfigurationProperties(prefix = "moderyo")
 *     public ModeryoProperties moderyoProperties() {
 *         return new ModeryoProperties();
 *     }
 *     
 *     @Bean
 *     public ModeryoClient moderyoClient(ModeryoProperties properties) {
 *         return ModeryoAutoConfiguration.createClient(properties);
 *     }
 * }
 * </pre>
 */
public class ModeryoAutoConfiguration {

    /**
     * Creates a ModeryoClient from properties.
     */
    public static ModeryoClient createClient(ModeryoProperties properties) {
        if (!properties.isEnabled()) {
            return null;
        }

        String apiKey = properties.getApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = System.getenv("MODERYO_API_KEY");
        }

        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException(
                "Moderyo API key not configured. Set 'moderyo.api-key' or MODERYO_API_KEY environment variable."
            );
        }

        ModeryoConfig config = ModeryoConfig.builder()
            .apiKey(apiKey)
            .baseUrl(properties.getBaseUrl())
            .timeout(properties.getTimeout())
            .maxRetries(properties.getMaxRetries())
            .build();

        return new ModeryoClient(config);
    }
}
