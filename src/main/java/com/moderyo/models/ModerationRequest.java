package com.moderyo.models;

import java.util.HashMap;
import java.util.Map;

/**
 * Moderation request with input, model, skip flags, and long text options.
 */
public class ModerationRequest {

    private final String input;
    private final String model;
    private final boolean longTextMode;
    private final Integer longTextThreshold;
    private final boolean skipProfanity;
    private final boolean skipThreat;
    private final boolean skipMaskedWord;

    private ModerationRequest(Builder builder) {
        this.input = builder.input;
        this.model = builder.model;
        this.longTextMode = builder.longTextMode;
        this.longTextThreshold = builder.longTextThreshold;
        this.skipProfanity = builder.skipProfanity;
        this.skipThreat = builder.skipThreat;
        this.skipMaskedWord = builder.skipMaskedWord;
    }

    public String getInput() { return input; }
    public String getModel() { return model; }
    public boolean isLongTextMode() { return longTextMode; }
    public Integer getLongTextThreshold() { return longTextThreshold; }
    public boolean isSkipProfanity() { return skipProfanity; }
    public boolean isSkipThreat() { return skipThreat; }
    public boolean isSkipMaskedWord() { return skipMaskedWord; }

    /** @deprecated Use getInput() instead */
    @Deprecated
    public String getContent() { return input; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("input", input);
        if (model != null) map.put("model", model);
        if (longTextMode) map.put("long_text_mode", true);
        if (longTextThreshold != null) map.put("long_text_threshold", longTextThreshold);
        if (skipProfanity) map.put("skip_profanity", true);
        if (skipThreat) map.put("skip_threat", true);
        if (skipMaskedWord) map.put("skip_masked_word", true);
        return map;
    }

    public static Builder builder() { return new Builder(); }

    public static ModerationRequest of(String input) {
        return builder().input(input).build();
    }

    public static class Builder {
        private String input;
        private String model;
        private boolean longTextMode;
        private Integer longTextThreshold;
        private boolean skipProfanity;
        private boolean skipThreat;
        private boolean skipMaskedWord;

        public Builder input(String input) { this.input = input; return this; }
        /** @deprecated Use input() instead */
        @Deprecated
        public Builder content(String content) { this.input = content; return this; }
        public Builder model(String model) { this.model = model; return this; }
        public Builder longTextMode(boolean longTextMode) { this.longTextMode = longTextMode; return this; }
        public Builder longTextThreshold(int longTextThreshold) { this.longTextThreshold = longTextThreshold; return this; }
        public Builder skipProfanity(boolean skipProfanity) { this.skipProfanity = skipProfanity; return this; }
        public Builder skipThreat(boolean skipThreat) { this.skipThreat = skipThreat; return this; }
        public Builder skipMaskedWord(boolean skipMaskedWord) { this.skipMaskedWord = skipMaskedWord; return this; }

        public ModerationRequest build() {
            if (input == null || input.isEmpty()) {
                throw new IllegalArgumentException("Input is required");
            }
            return new ModerationRequest(this);
        }
    }
}
