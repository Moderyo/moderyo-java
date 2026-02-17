package com.moderyo;

import com.moderyo.models.*;
import com.moderyo.exceptions.*;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ModeryoClientTest {

    @Test
    void testNewClient() {
        ModeryoClient client = new ModeryoClient("sk-test-key");
        assertNotNull(client);
    }

    @Test
    void testConfigBuilder() {
        ModeryoConfig config = ModeryoConfig.builder()
            .apiKey("sk-test-key")
            .baseUrl("https://custom.api.com")
            .maxRetries(5)
            .build();

        assertEquals("sk-test-key", config.getApiKey());
        assertEquals("https://custom.api.com", config.getBaseUrl());
        assertEquals(5, config.getMaxRetries());
    }

    @Test
    void testAllCategories() {
        assertEquals(27, ModeryoClient.ALL_CATEGORIES.size());
        assertTrue(ModeryoClient.ALL_CATEGORIES.contains("hate"));
        assertTrue(ModeryoClient.ALL_CATEGORIES.contains("hate/threatening"));
        assertTrue(ModeryoClient.ALL_CATEGORIES.contains("self-harm"));
        assertTrue(ModeryoClient.ALL_CATEGORIES.contains("child_sexual_content"));
        assertTrue(ModeryoClient.ALL_CATEGORIES.contains("extremism_violence_call"));
    }

    @Test
    void testCategories() {
        Categories categories = new Categories();
        assertFalse(categories.hasAny());

        categories.set("violence", true);
        categories.set("harassment", true);

        var triggered = categories.getTriggered();
        assertTrue(triggered.contains("violence"));
        assertTrue(triggered.contains("harassment"));
        assertFalse(triggered.contains("hate"));
        assertTrue(categories.hasAny());
        assertEquals(2, triggered.size());
    }

    @Test
    void testCategoriesFromMap() {
        Map<String, Object> data = new HashMap<>();
        data.put("hate", true);
        data.put("hate/threatening", false);
        data.put("self-harm", true);
        data.put("child_grooming", true);

        Categories cats = Categories.fromMap(data);
        assertTrue(cats.get("hate"));
        assertFalse(cats.get("hate/threatening"));
        assertTrue(cats.get("self-harm"));
        assertTrue(cats.get("child_grooming"));
        assertFalse(cats.get("violence"));
    }

    @Test
    void testCategoryScores() {
        CategoryScores scores = new CategoryScores();
        scores.set("violence", 0.1);
        scores.set("harassment", 0.8);
        scores.set("hate", 0.3);

        assertEquals("harassment", scores.getHighestCategory());
        assertEquals(0.8, scores.getHighestScore(), 0.001);

        Map<String, Double> above = scores.above(0.5);
        assertEquals(1, above.size());
        assertTrue(above.containsKey("harassment"));
    }

    @Test
    void testModerationResult() {
        ModerationResult result = new ModerationResult();
        result.setFlagged(true);

        ModerationResult.PolicyDecision pd = new ModerationResult.PolicyDecision();
        pd.setDecision("BLOCK");
        result.setPolicyDecision(pd);

        assertTrue(result.isBlocked());
        assertTrue(result.needsReview());
        assertFalse(result.isAllowed());
    }

    @Test
    void testModerationResultSafe() {
        ModerationResult result = new ModerationResult();
        result.setFlagged(false);

        assertFalse(result.isBlocked());
        assertFalse(result.needsReview());
        assertTrue(result.isAllowed());
        assertTrue(result.isSafe());
    }

    @Test
    void testModerationRequest() {
        ModerationRequest request = ModerationRequest.builder()
            .input("Test input")
            .model("custom-model")
            .skipProfanity(true)
            .longTextMode(true)
            .longTextThreshold(500)
            .build();

        assertEquals("Test input", request.getInput());
        assertEquals("custom-model", request.getModel());
        assertTrue(request.isSkipProfanity());
        assertTrue(request.isLongTextMode());
        assertEquals(500, request.getLongTextThreshold());

        Map<String, Object> map = request.toMap();
        assertEquals("Test input", map.get("input"));
        assertEquals("custom-model", map.get("model"));
        assertEquals(true, map.get("skip_profanity"));
        assertEquals(true, map.get("long_text_mode"));
        assertEquals(500, map.get("long_text_threshold"));
    }

    @Test
    void testModerationRequestOf() {
        ModerationRequest request = ModerationRequest.of("Hello");
        assertEquals("Hello", request.getInput());
    }

    @Test
    void testModerationRequestValidation() {
        assertThrows(IllegalArgumentException.class, () ->
            ModerationRequest.builder().build()
        );

        assertThrows(IllegalArgumentException.class, () ->
            ModerationRequest.builder().input("").build()
        );
    }

    @Test
    void testModerationOptions() {
        ModerationOptions options = ModerationOptions.builder()
            .mode("enforce")
            .risk("conservative")
            .debug(true)
            .playerId("player-42")
            .build();

        assertEquals("enforce", options.getMode());
        assertEquals("conservative", options.getRisk());
        assertTrue(options.isDebug());
        assertEquals("player-42", options.getPlayerId());
    }

    @Test
    void testBatchModerationResult() {
        ModerationResult r1 = new ModerationResult();
        ModerationResult.PolicyDecision pd1 = new ModerationResult.PolicyDecision();
        pd1.setDecision("ALLOW");
        r1.setPolicyDecision(pd1);

        ModerationResult r2 = new ModerationResult();
        r2.setFlagged(true);
        ModerationResult.PolicyDecision pd2 = new ModerationResult.PolicyDecision();
        pd2.setDecision("BLOCK");
        r2.setPolicyDecision(pd2);

        ModerationResult r3 = new ModerationResult();
        ModerationResult.PolicyDecision pd3 = new ModerationResult.PolicyDecision();
        pd3.setDecision("ALLOW");
        r3.setPolicyDecision(pd3);

        BatchModerationResult batch = new BatchModerationResult(List.of(r1, r2, r3));
        assertEquals(3, batch.getTotal());
        assertEquals(1, batch.getBlockedCount());
        assertTrue(batch.hasBlocked());
    }

    @Test
    void testSimplifiedScores() {
        Map<String, Object> data = new HashMap<>();
        data.put("toxicity", 0.85);
        data.put("hate", 0.3);
        data.put("violence", 0.9);

        ModerationResult.SimplifiedScores scores = ModerationResult.SimplifiedScores.fromMap(data);
        assertEquals(0.85, scores.getToxicity(), 0.001);
        assertEquals(0.3, scores.getHate(), 0.001);
        assertEquals(0.9, scores.getViolence(), 0.001);
        assertEquals(0.0, scores.getScam(), 0.001);
    }

    @Test
    void testPolicyDecisionFromMap() {
        Map<String, Object> data = new HashMap<>();
        data.put("decision", "BLOCK");
        data.put("rule_id", "rule-1");
        data.put("rule_name", "Violence Rule");
        data.put("reason", "High violence score");
        data.put("confidence", 0.95);
        data.put("severity", "high");

        Map<String, Object> tr = new HashMap<>();
        tr.put("category", "violence");
        tr.put("threshold", 0.5);
        tr.put("actual_value", 0.9);
        data.put("triggered_rule", tr);

        data.put("highlights", List.of(
            Map.of("text", "kill", "category", "violence", "start_index", 10, "end_index", 14)
        ));

        ModerationResult.PolicyDecision pd = ModerationResult.PolicyDecision.fromMap(data);
        assertNotNull(pd);
        assertEquals("BLOCK", pd.getDecision());
        assertEquals("rule-1", pd.getRuleId());
        assertEquals("Violence Rule", pd.getRuleName());
        assertEquals(0.95, pd.getConfidence(), 0.001);
        assertNotNull(pd.getTriggeredRule());
        assertEquals("violence", pd.getTriggeredRule().getCategory());
        assertEquals(1, pd.getHighlights().size());
        assertEquals("kill", pd.getHighlights().get(0).getText());
    }

    @Test
    void testExceptions() {
        AuthenticationException authEx = new AuthenticationException("Invalid key");
        assertEquals("AUTHENTICATION_ERROR", authEx.getCode());
        assertEquals(Integer.valueOf(401), authEx.getStatusCode());

        ValidationException valEx = new ValidationException("Invalid field", "input");
        assertEquals("input", valEx.getField());
        assertEquals(Integer.valueOf(400), valEx.getStatusCode());

        RateLimitException rateEx = new RateLimitException();
        assertEquals(60, rateEx.getRetryAfter().getSeconds());

        QuotaExceededException quotaEx = new QuotaExceededException();
        assertEquals(Integer.valueOf(402), quotaEx.getStatusCode());
    }
}
