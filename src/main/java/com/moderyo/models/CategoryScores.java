package com.moderyo.models;

import java.util.*;

/**
 * Per-category confidence scores 0–1 (27 categories).
 */
public class CategoryScores {

    private final Map<String, Double> scores = new LinkedHashMap<>();

    public CategoryScores() {
        for (String key : Categories.allKeys()) {
            scores.put(key, 0.0);
        }
    }

    /** Get score by JSON key (e.g. "self-harm/intent") */
    public double get(String category) {
        return scores.getOrDefault(category, 0.0);
    }

    /** Set score by JSON key */
    public void set(String category, double value) {
        if (scores.containsKey(category)) {
            scores.put(category, value);
        }
    }

    /** Returns categories above threshold */
    public Map<String, Double> above(double threshold) {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, Double> e : scores.entrySet()) {
            if (e.getValue() > threshold) {
                result.put(e.getKey(), e.getValue());
            }
        }
        return result;
    }

    /** Highest scoring category */
    public String getHighestCategory() {
        return scores.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .filter(e -> e.getValue() > 0)
            .map(Map.Entry::getKey)
            .orElse(null);
    }

    /** Highest score value */
    public double getHighestScore() {
        return scores.values().stream()
            .mapToDouble(Double::doubleValue)
            .max()
            .orElse(0.0);
    }

    /** Parse from JSON map */
    public static CategoryScores fromMap(Map<String, Object> data) {
        CategoryScores cs = new CategoryScores();
        if (data == null) return cs;
        for (String key : Categories.allKeys()) {
            Object val = data.get(key);
            if (val instanceof Number) {
                cs.scores.put(key, ((Number) val).doubleValue());
            }
        }
        return cs;
    }
}
