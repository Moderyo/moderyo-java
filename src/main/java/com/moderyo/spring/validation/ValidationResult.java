package com.moderyo.spring.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Result of content validation.
 */
public class ValidationResult {
    
    private final Map<String, List<String>> errors = new HashMap<>();

    public void addError(String field, String message) {
        errors.computeIfAbsent(field, k -> new ArrayList<>()).add(message);
    }

    public boolean isValid() {
        return errors.isEmpty();
    }

    public Map<String, List<String>> getErrors() {
        return errors;
    }

    public List<String> getFieldErrors(String field) {
        return errors.getOrDefault(field, List.of());
    }

    public List<String> getAllMessages() {
        List<String> messages = new ArrayList<>();
        errors.values().forEach(messages::addAll);
        return messages;
    }

    @Override
    public String toString() {
        if (isValid()) {
            return "Valid";
        }
        return "Invalid: " + errors;
    }
}
