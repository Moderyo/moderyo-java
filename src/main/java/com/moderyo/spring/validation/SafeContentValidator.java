package com.moderyo.spring.validation;

import com.moderyo.ModeryoClient;
import com.moderyo.models.ModerationResult;
import com.moderyo.exceptions.ModeryoException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

/**
 * Validator for @SafeContent annotation.
 * 
 * Usage with Spring:
 * <pre>
 * @Service
 * public class MessageService {
 *     private final SafeContentValidator validator;
 *     
 *     public MessageService(ModeryoClient client) {
 *         this.validator = new SafeContentValidator(client);
 *     }
 *     
 *     public void validateMessage(Message message) {
 *         ValidationResult result = validator.validate(message);
 *         if (!result.isValid()) {
 *             throw new InvalidContentException(result.getErrors());
 *         }
 *     }
 * }
 * </pre>
 */
public class SafeContentValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(SafeContentValidator.class);
    
    private final ModeryoClient client;

    public SafeContentValidator(ModeryoClient client) {
        this.client = client;
    }

    /**
     * Validate an object's @SafeContent annotated fields.
     */
    public ValidationResult validate(Object object) {
        ValidationResult result = new ValidationResult();
        
        if (object == null) {
            return result;
        }

        for (Field field : object.getClass().getDeclaredFields()) {
            SafeContent annotation = field.getAnnotation(SafeContent.class);
            if (annotation == null) {
                continue;
            }

            field.setAccessible(true);
            try {
                Object value = field.get(object);
                if (value instanceof String) {
                    String content = (String) value;
                    if (content != null && !content.isEmpty()) {
                        ModerationResult modResult = client.moderate(content);
                        
                        boolean isBlocked = modResult.isBlocked();
                        boolean isFlagged = modResult.needsReview() && annotation.blockOnFlag();
                        
                        if (isBlocked || isFlagged) {
                            result.addError(field.getName(), annotation.message());
                        }
                    }
                }
            } catch (IllegalAccessException e) {
                logger.error("Failed to access field: {}", field.getName(), e);
            } catch (ModeryoException e) {
                logger.error("Moderation failed for field: {}", field.getName(), e);
                // Optionally fail open or closed based on configuration
            }
        }

        return result;
    }

    /**
     * Validate a single string value.
     */
    public boolean isValid(String content) {
        return isValid(content, false);
    }

    /**
     * Validate a single string value with flag handling.
     */
    public boolean isValid(String content, boolean blockOnFlag) {
        if (content == null || content.isEmpty()) {
            return true;
        }

        try {
            ModerationResult result = client.moderate(content);
            
            if (result.isBlocked()) {
                return false;
            }
            
            if (blockOnFlag && result.needsReview()) {
                return false;
            }
            
            return true;
        } catch (ModeryoException e) {
            logger.error("Moderation failed", e);
            return true; // Fail open by default
        }
    }
}
