package com.moderyo.models;

/**
 * Options for moderation request headers (X-Moderyo-*).
 */
public class ModerationOptions {

    private String mode;       // enforce | shadow
    private String risk;       // conservative | balanced | aggressive
    private boolean debug;
    private String playerId;

    private ModerationOptions(Builder builder) {
        this.mode = builder.mode;
        this.risk = builder.risk;
        this.debug = builder.debug;
        this.playerId = builder.playerId;
    }

    public String getMode() { return mode; }
    public String getRisk() { return risk; }
    public boolean isDebug() { return debug; }
    public String getPlayerId() { return playerId; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String mode;
        private String risk;
        private boolean debug;
        private String playerId;

        public Builder mode(String mode) { this.mode = mode; return this; }
        public Builder risk(String risk) { this.risk = risk; return this; }
        public Builder debug(boolean debug) { this.debug = debug; return this; }
        public Builder playerId(String playerId) { this.playerId = playerId; return this; }

        public ModerationOptions build() { return new ModerationOptions(this); }
    }
}
