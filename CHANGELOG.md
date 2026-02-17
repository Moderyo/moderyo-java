# Changelog

## [2.0.7] - 2025-02-17

### Added
- Full content moderation with 27 categories
- Async moderation with `moderateAsync()`
- Batch moderation with `moderateBatch()`
- Policy decision support (ALLOW / FLAG / BLOCK)
- Long text analysis with sentence-level detail
- Detected phrases and abuse signals
- Moderation options (mode, risk level, debug, player ID)
- Builder-pattern configuration with `ModeryoConfig`
- Environment variable configuration with `fromEnv()`
- Automatic retry with exponential backoff
- Comprehensive exception hierarchy
- Spring Boot integration helpers (annotations, validation, auto-configuration)
- Full Javadoc documentation

### Categories
- 11 standard categories (hate, harassment, self-harm, sexual, violence)
- 4 self-harm safety categories
- 4 violence safety categories
- 4 child protection categories
- 4 extremism categories
