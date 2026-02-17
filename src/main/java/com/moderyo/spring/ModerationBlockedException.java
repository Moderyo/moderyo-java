package com.moderyo.spring;

import com.moderyo.exceptions.ModeryoException;
import com.moderyo.models.ModerationResult;

/**
 * Exception thrown when content is blocked by moderation.
 */
public class ModerationBlockedException extends ModeryoException {
    
    private final ModerationResult result;

    public ModerationBlockedException(ModerationResult result) {
        this(result, "Content blocked by moderation");
    }

    public ModerationBlockedException(ModerationResult result, String message) {
        super(message, "CONTENT_BLOCKED", 422);
        this.result = result;
    }

    public ModerationResult getResult() {
        return result;
    }

    public String getReason() {
        return result != null && result.getPolicyDecision() != null
            ? result.getPolicyDecision().getReason()
            : null;
    }
}
