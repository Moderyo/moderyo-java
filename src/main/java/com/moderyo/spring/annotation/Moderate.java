package com.moderyo.spring.annotation;

import java.lang.annotation.*;

/**
 * Marks a method to automatically moderate content before execution.
 * 
 * Usage:
 * <pre>
 * @Service
 * public class ChatService {
 *     
 *     @Moderate(field = "content")
 *     public void sendMessage(ChatMessage message) {
 *         // This method will throw ModerationBlockedException
 *         // if content is blocked
 *     }
 *     
 *     @Moderate(field = "text", throwOnFlag = true)
 *     public void postComment(String text) {
 *         // Content parameter will be moderated
 *     }
 * }
 * </pre>
 * 
 * Requires an AspectJ weaver or Spring AOP with appropriate interceptor.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Moderate {
    
    /**
     * Field name in the first parameter to moderate, 
     * or empty to moderate the first string parameter directly.
     */
    String field() default "";
    
    /**
     * Whether to throw exception for flagged content (not just blocked).
     */
    boolean throwOnFlag() default false;
    
    /**
     * Custom error message when moderation blocks content.
     */
    String message() default "Content blocked by moderation";
}
