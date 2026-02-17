package com.moderyo;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moderyo.exceptions.*;
import com.moderyo.models.*;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Moderyo API client for content moderation (v2.0.7).
 *
 * @see <a href="https://docs.moderyo.com">Moderyo Documentation</a>
 */
public class ModeryoClient {

    private static final Logger logger = LoggerFactory.getLogger(ModeryoClient.class);
    public static final String SDK_VERSION = "2.0.7";
    private static final MediaType JSON_TYPE = MediaType.parse("application/json; charset=utf-8");

    /** All 27 supported categories */
    public static final List<String> ALL_CATEGORIES = Categories.allKeys();

    private final ModeryoConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ModeryoClient(String apiKey) {
        this(ModeryoConfig.builder().apiKey(apiKey).build());
    }

    public ModeryoClient(ModeryoConfig config) {
        this.config = config;
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(config.getTimeout())
            .readTimeout(config.getTimeout())
            .writeTimeout(config.getTimeout())
            .build();
        this.objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static ModeryoClient fromEnv() {
        return new ModeryoClient(ModeryoConfig.fromEnv());
    }

    // ─── Moderate ───

    /** Moderate a single string. */
    public ModerationResult moderate(String input) {
        return moderate(ModerationRequest.of(input), null);
    }

    /** Moderate with options (mode, risk, debug, playerId). */
    public ModerationResult moderate(String input, ModerationOptions options) {
        return moderate(ModerationRequest.of(input), options);
    }

    /** Moderate with full request (skip flags, long text). */
    public ModerationResult moderate(ModerationRequest request) {
        return moderate(request, null);
    }

    /** Moderate with full request and options. */
    public ModerationResult moderate(ModerationRequest request, ModerationOptions options) {
        if (request.getInput() == null || request.getInput().isEmpty()) {
            throw new ValidationException("Input is required", "input");
        }

        Map<String, Object> body = request.toMap();
        if (body.get("model") == null) {
            body.put("model", config.getDefaultModel());
        }

        Map<String, String> headers = buildHeaders(options);
        Map<String, Object> response = executeRequest("POST", "/v1/moderation", body, headers);
        return transformResponse(response);
    }

    // ─── Async ───

    public CompletableFuture<ModerationResult> moderateAsync(String input) {
        return CompletableFuture.supplyAsync(() -> moderate(input));
    }

    public CompletableFuture<ModerationResult> moderateAsync(ModerationRequest request, ModerationOptions options) {
        return CompletableFuture.supplyAsync(() -> moderate(request, options));
    }

    // ─── Batch ───

    public BatchModerationResult moderateBatch(List<String> inputs) {
        return moderateBatch(inputs, null);
    }

    public BatchModerationResult moderateBatch(List<String> inputs, ModerationOptions options) {
        List<ModerationResult> results = new ArrayList<>();
        for (String input : inputs) {
            results.add(moderate(input, options));
        }
        return new BatchModerationResult(results);
    }

    // ─── Health ───

    public boolean healthCheck() {
        try {
            executeRequest("GET", "/health", null, null);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // ─── Internals ───

    private Map<String, String> buildHeaders(ModerationOptions options) {
        Map<String, String> headers = new HashMap<>();
        if (options == null) return headers;
        if (options.getMode() != null) headers.put("X-Moderyo-Mode", options.getMode());
        if (options.getRisk() != null) headers.put("X-Moderyo-Risk", options.getRisk());
        if (options.isDebug()) headers.put("X-Moderyo-Debug", "true");
        if (options.getPlayerId() != null) headers.put("X-Moderyo-Player-Id", options.getPlayerId());
        return headers;
    }

    @SuppressWarnings("unchecked")
    private ModerationResult transformResponse(Map<String, Object> data) {
        ModerationResult result = new ModerationResult();
        result.setId(str(data.get("id")));
        result.setModel(str(data.get("model")));

        // Parse results[0]
        List<Map<String, Object>> results = (List<Map<String, Object>>) data.get("results");
        if (results != null && !results.isEmpty()) {
            Map<String, Object> r = results.get(0);
            result.setFlagged(r.get("flagged") instanceof Boolean && (Boolean) r.get("flagged"));
            result.setCategories(Categories.fromMap((Map<String, Object>) r.get("categories")));
            result.setCategoryScores(CategoryScores.fromMap((Map<String, Object>) r.get("category_scores")));
        }

        // Simplified scores (top-level)
        result.setScores(ModerationResult.SimplifiedScores.fromMap((Map<String, Object>) data.get("scores")));

        // Policy decision
        result.setPolicyDecision(ModerationResult.PolicyDecision.fromMap((Map<String, Object>) data.get("policy_decision")));

        // Detected phrases
        List<Map<String, Object>> phrases = (List<Map<String, Object>>) data.get("detected_phrases");
        if (phrases != null) {
            List<ModerationResult.DetectedPhrase> dpList = new ArrayList<>();
            for (Map<String, Object> p : phrases) {
                dpList.add(ModerationResult.DetectedPhrase.fromMap(p));
            }
            result.setDetectedPhrases(dpList);
        }

        // Long text analysis
        result.setLongTextAnalysis(ModerationResult.LongTextAnalysis.fromMap((Map<String, Object>) data.get("long_text_analysis")));

        // Abuse signals
        result.setAbuseSignals((Map<String, Object>) data.get("abuse_signals"));

        // Shadow decision
        result.setShadowDecision(str(data.get("shadow_decision")));

        return result;
    }

    private Map<String, Object> executeRequest(String method, String path, Map<String, Object> body, Map<String, String> extraHeaders) {
        Exception lastException = null;

        for (int attempt = 0; attempt <= config.getMaxRetries(); attempt++) {
            try {
                return doRequest(method, path, body, extraHeaders);
            } catch (RateLimitException e) {
                lastException = e;
                if (attempt < config.getMaxRetries()) {
                    logger.warn("Rate limited. Retrying in {}s...", e.getRetryAfter().getSeconds());
                    sleep(e.getRetryAfter());
                }
            } catch (NetworkException e) {
                lastException = e;
                if (attempt < config.getMaxRetries()) {
                    Duration delay = config.getRetryDelay().multipliedBy((long) Math.pow(2, attempt));
                    logger.warn("Network error. Retrying in {}s...", delay.getSeconds());
                    sleep(delay);
                }
            } catch (ModeryoException e) {
                throw e;
            }
        }

        if (lastException instanceof ModeryoException) {
            throw (ModeryoException) lastException;
        }
        throw new ModeryoException("Request failed: " + (lastException != null ? lastException.getMessage() : "unknown error"));
    }

    private Map<String, Object> doRequest(String method, String path, Map<String, Object> body, Map<String, String> extraHeaders) {
        Request.Builder rb = new Request.Builder()
            .url(config.getBaseUrl() + path)
            .header("Authorization", "Bearer " + config.getApiKey())
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .header("User-Agent", "moderyo-java/" + SDK_VERSION);

        if (extraHeaders != null) {
            for (Map.Entry<String, String> h : extraHeaders.entrySet()) {
                rb.header(h.getKey(), h.getValue());
            }
        }

        if (body != null) {
            try {
                String json = objectMapper.writeValueAsString(body);
                rb.method(method, RequestBody.create(json, JSON_TYPE));
            } catch (IOException e) {
                throw new ModeryoException("Failed to serialize request", e);
            }
        } else {
            rb.method(method, null);
        }

        try (Response response = httpClient.newCall(rb.build()).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                handleErrorResponse(response.code(), responseBody, response.headers());
            }

            if (responseBody.isEmpty()) {
                return new HashMap<>();
            }

            return objectMapper.readValue(responseBody, new TypeReference<Map<String, Object>>() {});
        } catch (IOException e) {
            throw new NetworkException("Network error: " + e.getMessage(), e);
        }
    }

    private void handleErrorResponse(int statusCode, String body, Headers headers) {
        String message = "Unknown error";

        try {
            Map<String, Object> json = objectMapper.readValue(body, new TypeReference<Map<String, Object>>() {});
            if (json.containsKey("error")) {
                Object err = json.get("error");
                if (err instanceof Map) {
                    message = str(((Map<?, ?>) err).get("message"));
                } else if (err instanceof String) {
                    message = (String) err;
                }
            }
            if ("Unknown error".equals(message)) {
                if (json.containsKey("message")) message = str(json.get("message"));
                else if (json.containsKey("detail")) message = str(json.get("detail"));
            }
        } catch (IOException ignored) {}

        switch (statusCode) {
            case 400: case 422: throw new ValidationException(message);
            case 401: throw new AuthenticationException(message);
            case 402: throw new QuotaExceededException(message);
            case 429:
                Duration retryAfter = Duration.ofSeconds(60);
                String retryHeader = headers.get("Retry-After");
                if (retryHeader != null) {
                    try { retryAfter = Duration.ofSeconds(Long.parseLong(retryHeader)); } catch (NumberFormatException ignored) {}
                }
                throw new RateLimitException(message, retryAfter);
            default: throw new ModeryoException(message, "API_ERROR", statusCode);
        }
    }

    private void sleep(Duration duration) {
        try {
            TimeUnit.MILLISECONDS.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String str(Object o) {
        return o instanceof String ? (String) o : "";
    }
}
