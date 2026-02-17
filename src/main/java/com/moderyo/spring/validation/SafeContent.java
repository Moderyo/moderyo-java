package com.moderyo.spring.validation;

import java.lang.annotation.*;

/**
 * Validates that string content is safe according to Moderyo moderation.
 * 
 * Usage:
 * <pre>
 * public class Message {
 *     @SafeContent
 *     private String content;
 * 
 *     @SafeContent(blockOnFlag = true)
 *     private String username;
 * }
 * </pre>
 * 
 * Register the validator in your Spring configuration:
 * <pre>
 * @Bean
 * public SafeContentValidator safeContentValidator(ModeryoClient client) {
 *     return new SafeContentValidator(client);
 * }
 * </pre>
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SafeContent {
    
    /**
     * Error message when validation fails.
     */
    String message() default "Content contains inappropriate material";
    
    /**
     * Whether to block content that is flagged for review.
     */
    boolean blockOnFlag() default false;
}
