package com.moderyo.models;

import java.util.*;

/**
 * Full moderation result with all response fields.
 */
public class ModerationResult {

    private String id;
    private String model;
    private boolean flagged;
    private Categories categories;
    private CategoryScores categoryScores;
    private SimplifiedScores scores;
    private PolicyDecision policyDecision;
    private List<DetectedPhrase> detectedPhrases;
    private LongTextAnalysis longTextAnalysis;
    private Map<String, Object> abuseSignals;
    private String shadowDecision;

    public ModerationResult() {
        this.categories = new Categories();
        this.categoryScores = new CategoryScores();
        this.scores = new SimplifiedScores();
        this.detectedPhrases = new ArrayList<>();
    }

    // ── Getters / Setters ──

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }
    public Categories getCategories() { return categories; }
    public void setCategories(Categories categories) { this.categories = categories; }
    public CategoryScores getCategoryScores() { return categoryScores; }
    public void setCategoryScores(CategoryScores categoryScores) { this.categoryScores = categoryScores; }
    public SimplifiedScores getScores() { return scores; }
    public void setScores(SimplifiedScores scores) { this.scores = scores; }
    public PolicyDecision getPolicyDecision() { return policyDecision; }
    public void setPolicyDecision(PolicyDecision policyDecision) { this.policyDecision = policyDecision; }
    public List<DetectedPhrase> getDetectedPhrases() { return detectedPhrases; }
    public void setDetectedPhrases(List<DetectedPhrase> detectedPhrases) { this.detectedPhrases = detectedPhrases; }
    public LongTextAnalysis getLongTextAnalysis() { return longTextAnalysis; }
    public void setLongTextAnalysis(LongTextAnalysis longTextAnalysis) { this.longTextAnalysis = longTextAnalysis; }
    public Map<String, Object> getAbuseSignals() { return abuseSignals; }
    public void setAbuseSignals(Map<String, Object> abuseSignals) { this.abuseSignals = abuseSignals; }
    public String getShadowDecision() { return shadowDecision; }
    public void setShadowDecision(String shadowDecision) { this.shadowDecision = shadowDecision; }

    // ── Convenience methods ──

    public boolean isBlocked() {
        return policyDecision != null && "BLOCK".equals(policyDecision.getDecision());
    }

    public boolean needsReview() {
        return flagged || (policyDecision != null && "FLAG".equals(policyDecision.getDecision()));
    }

    public boolean isAllowed() {
        return !isBlocked() && !needsReview();
    }

    /** Back-compat alias */
    public boolean shouldBlock() { return isBlocked(); }
    public boolean isSafe() { return isAllowed(); }

    public List<String> getTriggeredCategories() {
        return categories != null ? categories.getTriggered() : List.of();
    }

    public String getHighestRiskCategory() {
        return categoryScores != null ? categoryScores.getHighestCategory() : null;
    }

    /* ─── Simplified Scores ─── */

    public static class SimplifiedScores {
        private double toxicity;
        private double hate;
        private double harassment;
        private double scam;
        private double violence;
        private double fraud;

        public double getToxicity() { return toxicity; }
        public void setToxicity(double toxicity) { this.toxicity = toxicity; }
        public double getHate() { return hate; }
        public void setHate(double hate) { this.hate = hate; }
        public double getHarassment() { return harassment; }
        public void setHarassment(double harassment) { this.harassment = harassment; }
        public double getScam() { return scam; }
        public void setScam(double scam) { this.scam = scam; }
        public double getViolence() { return violence; }
        public void setViolence(double violence) { this.violence = violence; }
        public double getFraud() { return fraud; }
        public void setFraud(double fraud) { this.fraud = fraud; }

        @SuppressWarnings("unchecked")
        public static SimplifiedScores fromMap(Map<String, Object> data) {
            SimplifiedScores s = new SimplifiedScores();
            if (data == null) return s;
            s.toxicity = num(data.get("toxicity"));
            s.hate = num(data.get("hate"));
            s.harassment = num(data.get("harassment"));
            s.scam = num(data.get("scam"));
            s.violence = num(data.get("violence"));
            s.fraud = num(data.get("fraud"));
            return s;
        }
    }

    /* ─── Policy Decision ─── */

    public static class PolicyDecision {
        private String decision = "ALLOW";
        private String ruleId;
        private String ruleName;
        private String reason;
        private Double confidence;
        private String severity;
        private TriggeredRule triggeredRule;
        private List<Highlight> highlights = new ArrayList<>();

        public String getDecision() { return decision; }
        public void setDecision(String decision) { this.decision = decision; }
        public String getRuleId() { return ruleId; }
        public void setRuleId(String ruleId) { this.ruleId = ruleId; }
        public String getRuleName() { return ruleName; }
        public void setRuleName(String ruleName) { this.ruleName = ruleName; }
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        public Double getConfidence() { return confidence; }
        public void setConfidence(Double confidence) { this.confidence = confidence; }
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        public TriggeredRule getTriggeredRule() { return triggeredRule; }
        public void setTriggeredRule(TriggeredRule triggeredRule) { this.triggeredRule = triggeredRule; }
        public List<Highlight> getHighlights() { return highlights; }
        public void setHighlights(List<Highlight> highlights) { this.highlights = highlights; }

        @SuppressWarnings("unchecked")
        public static PolicyDecision fromMap(Map<String, Object> data) {
            if (data == null) return null;
            PolicyDecision pd = new PolicyDecision();
            pd.decision = str(data.get("decision"), "ALLOW");
            pd.ruleId = str(data.get("rule_id"), null);
            pd.ruleName = str(data.get("rule_name"), null);
            pd.reason = str(data.get("reason"), null);
            pd.confidence = data.get("confidence") instanceof Number ? ((Number) data.get("confidence")).doubleValue() : null;
            pd.severity = str(data.get("severity"), null);
            pd.triggeredRule = TriggeredRule.fromMap((Map<String, Object>) data.get("triggered_rule"));
            List<Map<String, Object>> hlList = (List<Map<String, Object>>) data.get("highlights");
            if (hlList != null) {
                for (Map<String, Object> h : hlList) {
                    pd.highlights.add(Highlight.fromMap(h));
                }
            }
            return pd;
        }
    }

    public static class TriggeredRule {
        private String id;
        private String type;
        private String category;
        private Double threshold;
        private Double actualValue;
        private String matched;

        public String getId() { return id; }
        public String getType() { return type; }
        public String getCategory() { return category; }
        public Double getThreshold() { return threshold; }
        public Double getActualValue() { return actualValue; }
        public String getMatched() { return matched; }

        public static TriggeredRule fromMap(Map<String, Object> data) {
            if (data == null) return null;
            TriggeredRule tr = new TriggeredRule();
            tr.id = str(data.get("id"), null);
            tr.type = str(data.get("type"), null);
            tr.category = str(data.get("category"), null);
            tr.threshold = data.get("threshold") instanceof Number ? ((Number) data.get("threshold")).doubleValue() : null;
            tr.actualValue = data.get("actual_value") instanceof Number ? ((Number) data.get("actual_value")).doubleValue() : null;
            tr.matched = str(data.get("matched"), null);
            return tr;
        }
    }

    public static class Highlight {
        private String text;
        private String category;
        private Integer startIndex;
        private Integer endIndex;

        public String getText() { return text; }
        public String getCategory() { return category; }
        public Integer getStartIndex() { return startIndex; }
        public Integer getEndIndex() { return endIndex; }

        public static Highlight fromMap(Map<String, Object> data) {
            Highlight h = new Highlight();
            h.text = str(data.get("text"), "");
            h.category = str(data.get("category"), "");
            h.startIndex = data.get("start_index") instanceof Number ? ((Number) data.get("start_index")).intValue() : null;
            h.endIndex = data.get("end_index") instanceof Number ? ((Number) data.get("end_index")).intValue() : null;
            return h;
        }
    }

    /* ─── Detected Phrase ─── */

    public static class DetectedPhrase {
        private String text;
        private String label;

        public String getText() { return text; }
        public String getLabel() { return label; }

        public static DetectedPhrase fromMap(Map<String, Object> data) {
            DetectedPhrase dp = new DetectedPhrase();
            dp.text = str(data.get("text"), "");
            dp.label = str(data.get("label"), "");
            return dp;
        }
    }

    /* ─── Long Text Analysis ─── */

    public static class LongTextAnalysis {
        private double overallToxicity;
        private double maxToxicity;
        private double top3MeanToxicity;
        private double decisionConfidence;
        private double signalConfidence;
        private List<SentenceAnalysis> sentences = new ArrayList<>();
        private List<LongTextHighlight> highlights = new ArrayList<>();
        private ProcessingInfo processing;

        public double getOverallToxicity() { return overallToxicity; }
        public double getMaxToxicity() { return maxToxicity; }
        public double getTop3MeanToxicity() { return top3MeanToxicity; }
        public double getDecisionConfidence() { return decisionConfidence; }
        public double getSignalConfidence() { return signalConfidence; }
        public List<SentenceAnalysis> getSentences() { return sentences; }
        public List<LongTextHighlight> getHighlights() { return highlights; }
        public ProcessingInfo getProcessing() { return processing; }

        @SuppressWarnings("unchecked")
        public static LongTextAnalysis fromMap(Map<String, Object> data) {
            if (data == null) return null;
            LongTextAnalysis lta = new LongTextAnalysis();
            lta.overallToxicity = num(data.get("overall_toxicity"));
            lta.maxToxicity = num(data.get("max_toxicity"));
            lta.top3MeanToxicity = num(data.get("top3_mean_toxicity"));
            lta.decisionConfidence = num(data.get("decision_confidence"));
            lta.signalConfidence = num(data.get("signal_confidence"));
            List<Map<String, Object>> sList = (List<Map<String, Object>>) data.get("sentences");
            if (sList != null) {
                for (Map<String, Object> s : sList) {
                    lta.sentences.add(SentenceAnalysis.fromMap(s));
                }
            }
            List<Map<String, Object>> hList = (List<Map<String, Object>>) data.get("highlights");
            if (hList != null) {
                for (Map<String, Object> h : hList) {
                    lta.highlights.add(LongTextHighlight.fromMap(h));
                }
            }
            lta.processing = ProcessingInfo.fromMap((Map<String, Object>) data.get("processing"));
            return lta;
        }
    }

    public static class SentenceAnalysis {
        private String text;
        private double score;
        private boolean flagged;
        private String category;

        public String getText() { return text; }
        public double getScore() { return score; }
        public boolean isFlagged() { return flagged; }
        public String getCategory() { return category; }

        public static SentenceAnalysis fromMap(Map<String, Object> data) {
            SentenceAnalysis sa = new SentenceAnalysis();
            sa.text = str(data.get("text"), "");
            sa.score = num(data.get("score"));
            sa.flagged = data.get("flagged") instanceof Boolean && (Boolean) data.get("flagged");
            sa.category = str(data.get("category"), "");
            return sa;
        }
    }

    public static class LongTextHighlight {
        private String text;
        private String category;
        private double score;
        private Integer sentenceIndex;

        public String getText() { return text; }
        public String getCategory() { return category; }
        public double getScore() { return score; }
        public Integer getSentenceIndex() { return sentenceIndex; }

        public static LongTextHighlight fromMap(Map<String, Object> data) {
            LongTextHighlight h = new LongTextHighlight();
            h.text = str(data.get("text"), "");
            h.category = str(data.get("category"), "");
            h.score = num(data.get("score"));
            h.sentenceIndex = data.get("sentence_index") instanceof Number ? ((Number) data.get("sentence_index")).intValue() : null;
            return h;
        }
    }

    public static class ProcessingInfo {
        private String mode;
        private Integer originalCharCount;
        private Integer processedCharCount;
        private boolean truncated;
        private Double inferenceTimeMs;

        public String getMode() { return mode; }
        public Integer getOriginalCharCount() { return originalCharCount; }
        public Integer getProcessedCharCount() { return processedCharCount; }
        public boolean isTruncated() { return truncated; }
        public Double getInferenceTimeMs() { return inferenceTimeMs; }

        public static ProcessingInfo fromMap(Map<String, Object> data) {
            if (data == null) return null;
            ProcessingInfo pi = new ProcessingInfo();
            pi.mode = str(data.get("mode"), null);
            pi.originalCharCount = data.get("original_char_count") instanceof Number ? ((Number) data.get("original_char_count")).intValue() : null;
            pi.processedCharCount = data.get("processed_char_count") instanceof Number ? ((Number) data.get("processed_char_count")).intValue() : null;
            pi.truncated = data.get("truncated") instanceof Boolean && (Boolean) data.get("truncated");
            pi.inferenceTimeMs = data.get("inference_time_ms") instanceof Number ? ((Number) data.get("inference_time_ms")).doubleValue() : null;
            return pi;
        }
    }

    // ── Helpers ──

    private static double num(Object o) {
        return o instanceof Number ? ((Number) o).doubleValue() : 0.0;
    }

    private static String str(Object o, String def) {
        return o instanceof String ? (String) o : def;
    }
}
