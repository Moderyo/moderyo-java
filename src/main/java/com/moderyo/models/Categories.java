package com.moderyo.models;

import java.util.*;

/**
 * Per-category boolean flags (27 categories).
 */
public class Categories {

    private static final Map<String, String> KEY_MAP = new LinkedHashMap<>();

    static {
        // Standard (11)
        KEY_MAP.put("hate", "hate");
        KEY_MAP.put("hate/threatening", "hateThreatening");
        KEY_MAP.put("harassment", "harassment");
        KEY_MAP.put("harassment/threatening", "harassmentThreatening");
        KEY_MAP.put("self-harm", "selfHarm");
        KEY_MAP.put("self-harm/intent", "selfHarmIntent");
        KEY_MAP.put("self-harm/instructions", "selfHarmInstructions");
        KEY_MAP.put("sexual", "sexual");
        KEY_MAP.put("sexual/minors", "sexualMinors");
        KEY_MAP.put("violence", "violence");
        KEY_MAP.put("violence/graphic", "violenceGraphic");
        // Safety: Self-Harm (4)
        KEY_MAP.put("self_harm_ideation", "selfHarmIdeation");
        KEY_MAP.put("self_harm_intent", "safetySelfHarmIntent");
        KEY_MAP.put("self_harm_instruction", "selfHarmInstruction");
        KEY_MAP.put("self_harm_support", "selfHarmSupport");
        // Safety: Violence (4)
        KEY_MAP.put("violence_general", "violenceGeneral");
        KEY_MAP.put("violence_severe", "violenceSevere");
        KEY_MAP.put("violence_instruction", "violenceInstruction");
        KEY_MAP.put("violence_glorification", "violenceGlorification");
        // Safety: Child Protection (4)
        KEY_MAP.put("child_sexual_content", "childSexualContent");
        KEY_MAP.put("minor_sexualization", "minorSexualization");
        KEY_MAP.put("child_grooming", "childGrooming");
        KEY_MAP.put("age_mention_risk", "ageMentionRisk");
        // Safety: Extremism (4)
        KEY_MAP.put("extremism_violence_call", "extremismViolenceCall");
        KEY_MAP.put("extremism_propaganda", "extremismPropaganda");
        KEY_MAP.put("extremism_support", "extremismSupport");
        KEY_MAP.put("extremism_symbol_reference", "extremismSymbolReference");
    }

    private final Map<String, Boolean> flags = new LinkedHashMap<>();

    public Categories() {
        for (String key : KEY_MAP.keySet()) {
            flags.put(key, false);
        }
    }

    /** Get category flag by JSON key (e.g. "hate/threatening") */
    public boolean get(String category) {
        return Boolean.TRUE.equals(flags.get(category));
    }

    /** Set category flag by JSON key */
    public void set(String category, boolean value) {
        if (flags.containsKey(category)) {
            flags.put(category, value);
        }
    }

    /** Returns all triggered category keys */
    public List<String> getTriggered() {
        List<String> triggered = new ArrayList<>();
        for (Map.Entry<String, Boolean> e : flags.entrySet()) {
            if (Boolean.TRUE.equals(e.getValue())) {
                triggered.add(e.getKey());
            }
        }
        return triggered;
    }

    public boolean hasAny() {
        return flags.containsValue(true);
    }

    /** Parse from JSON map */
    public static Categories fromMap(Map<String, Object> data) {
        Categories cats = new Categories();
        if (data == null) return cats;
        for (String key : KEY_MAP.keySet()) {
            Object val = data.get(key);
            if (val instanceof Boolean) {
                cats.flags.put(key, (Boolean) val);
            }
        }
        return cats;
    }

    /** All 27 category keys */
    public static List<String> allKeys() {
        return new ArrayList<>(KEY_MAP.keySet());
    }
}
