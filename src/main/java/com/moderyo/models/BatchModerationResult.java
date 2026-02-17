package com.moderyo.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of batch content moderation.
 */
public class BatchModerationResult {

    private final List<ModerationResult> results;

    public BatchModerationResult(List<ModerationResult> results) {
        this.results = results != null ? results : new ArrayList<>();
    }

    public List<ModerationResult> getResults() { return results; }
    public int getTotal() { return results.size(); }

    public List<ModerationResult> getBlocked() {
        List<ModerationResult> blocked = new ArrayList<>();
        for (ModerationResult r : results) {
            if (r.isBlocked()) blocked.add(r);
        }
        return blocked;
    }

    public List<ModerationResult> getFlagged() {
        List<ModerationResult> flagged = new ArrayList<>();
        for (ModerationResult r : results) {
            if (r.needsReview()) flagged.add(r);
        }
        return flagged;
    }

    public boolean hasBlocked() {
        return results.stream().anyMatch(ModerationResult::isBlocked);
    }

    public int getBlockedCount() { return getBlocked().size(); }
    public int getFlaggedCount() { return getFlagged().size(); }
}
