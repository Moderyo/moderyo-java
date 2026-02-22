# Moderyo Java SDK

Official Java SDK for the [Moderyo](https://moderyo.com) Content Moderation API.

[![GitHub](https://img.shields.io/github/v/release/Moderyo/moderyo-java)](https://github.com/Moderyo/moderyo-java/packages)
[![CI](https://github.com/Moderyo/moderyo-java/actions/workflows/ci.yml/badge.svg)](https://github.com/Moderyo/moderyo-java/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## Installation

### Maven

```xml
<dependency>
    <groupId>com.moderyo</groupId>
    <artifactId>moderyo-sdk</artifactId>
    <version>2.0.7</version>
</dependency>
```

### Gradle

```groovy
implementation 'com.moderyo:moderyo-sdk:2.0.7'
```

## Quick Start

```java
import com.moderyo.ModeryoClient;
import com.moderyo.models.ModerationResult;

public class Example {
    public static void main(String[] args) {
        // Create client
        ModeryoClient client = new ModeryoClient("your-api-key");

        // Moderate content
        ModerationResult result = client.moderate("Hello, how are you?");

        System.out.println("Flagged: " + result.isFlagged());
        System.out.println("Blocked: " + result.isBlocked());
        System.out.println("Safe: " + result.isSafe());

        if (result.getPolicyDecision() != null) {
            System.out.println("Decision: " + result.getPolicyDecision().getDecision());
        }
    }
}
```

## Configuration

### Builder Pattern

```java
import com.moderyo.ModeryoConfig;
import java.time.Duration;

ModeryoConfig config = ModeryoConfig.builder()
    .apiKey("your-api-key")
    .baseUrl("https://api.moderyo.com")
    .timeout(Duration.ofSeconds(30))
    .maxRetries(3)
    .build();

ModeryoClient client = new ModeryoClient(config);
```

### Environment Variables

```bash
export MODERYO_API_KEY=your-api-key
export MODERYO_BASE_URL=https://api.moderyo.com  # optional
export MODERYO_TIMEOUT=30                         # optional, seconds
```

```java
ModeryoClient client = ModeryoClient.fromEnv();
```

## Features

### Moderation Options

```java
import com.moderyo.models.ModerationOptions;

ModerationOptions options = ModerationOptions.builder()
    .mode("enforce")
    .risk("conservative")
    .debug(true)
    .playerId("player-42")
    .build();

ModerationResult result = client.moderate("some text", options);
```

### Advanced Request

```java
import com.moderyo.models.ModerationRequest;

ModerationRequest request = ModerationRequest.builder()
    .input("Check this content")
    .model("omni-moderation-latest")
    .longTextMode(true)
    .longTextThreshold(500)
    .skipProfanity(true)
    .build();

ModerationResult result = client.moderate(request);
```

### Async Moderation

```java
client.moderateAsync("async content").thenAccept(result -> {
    System.out.println("Decision: " + result.getPolicyDecision().getDecision());
});
```

### Batch Moderation

```java
List<String> inputs = List.of("text 1", "text 2", "text 3");
BatchModerationResult batch = client.moderateBatch(inputs);

System.out.println("Total: " + batch.getTotal());
System.out.println("Blocked: " + batch.getBlockedCount());
```

### Working with Results

```java
ModerationResult result = client.moderate("some text");

// Policy decision
if (result.isBlocked()) {
    System.out.println("Content blocked!");
    System.out.println("Reason: " + result.getPolicyDecision().getReason());
}

// Category flags
List<String> triggered = result.getTriggeredCategories();

// Category scores
String highestRisk = result.getHighestRiskCategory();

// Simplified scores
double toxicity = result.getScores().getToxicity();

// Detected phrases
for (ModerationResult.DetectedPhrase phrase : result.getDetectedPhrases()) {
    System.out.println(phrase.getLabel() + ": " + phrase.getText());
}
```

### Health Check

```java
boolean healthy = client.healthCheck();
```

## Categories

27 moderation categories organized in 5 groups:

| Group | Categories |
|-------|-----------|
| **Standard** (11) | hate, hate/threatening, harassment, harassment/threatening, self-harm, self-harm/intent, self-harm/instructions, sexual, sexual/minors, violence, violence/graphic |
| **Self-Harm Safety** (4) | self_harm_ideation, self_harm_intent, self_harm_instruction, self_harm_support |
| **Violence Safety** (4) | violence_general, violence_severe, violence_instruction, violence_glorification |
| **Child Protection** (4) | child_sexual_content, minor_sexualization, child_grooming, age_mention_risk |
| **Extremism** (4) | extremism_violence_call, extremism_propaganda, extremism_support, extremism_symbol_reference |

## Spring Boot Integration

The SDK includes Spring Boot integration helpers:

```java
import com.moderyo.spring.*;
import com.moderyo.spring.validation.*;

// Auto-configuration helper
ModeryoClient client = ModeryoAutoConfiguration.createClient(properties);

// Field validation
SafeContentValidator validator = new SafeContentValidator(client);
boolean safe = validator.isValid("some content");

// Object validation with @SafeContent annotations
ValidationResult result = validator.validate(myObject);
```

## Exception Handling

```java
import com.moderyo.exceptions.*;

try {
    ModerationResult result = client.moderate("test");
} catch (AuthenticationException e) {
    // Invalid API key (401)
} catch (RateLimitException e) {
    // Rate limited (429) - retry after e.getRetryAfter()
} catch (QuotaExceededException e) {
    // Quota exceeded (402)
} catch (ValidationException e) {
    // Invalid request (400/422)
} catch (NetworkException e) {
    // Network/connection error
} catch (ModeryoException e) {
    // Other API error
}
```

## Requirements

- Java 11+
- Dependencies: OkHttp 4.x, Jackson 2.x, SLF4J 2.x

## Links

- **GitHub Packages:** [Moderyo/moderyo-java/packages](https://github.com/Moderyo/moderyo-java/packages)
- **Documentation:** [docs.moderyo.com/sdk/java](https://docs.moderyo.com/sdk/java)
- **Playground:** [playground-examples/java](https://github.com/Moderyo/playground-examples/tree/main/java)
- **Website:** [moderyo.com](https://moderyo.com)

## License

MIT License - see [LICENSE](LICENSE) for details.
