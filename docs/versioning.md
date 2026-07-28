# Versioning Policy

SpringSearchKit uses **Semantic Versioning** (MAJOR.MINOR.PATCH):

- **MAJOR**: Breaking changes to public API
- **MINOR**: Backward-compatible new features
- **PATCH**: Backward-compatible bug fixes

## Pre-1.0

- Versi `0.x` dapat memiliki breaking changes
- Setiap breaking change disertai migration notes
- Public API dianggap tidak stabil hingga `v1.0.0`

## Compatibility

| Component | Version Baseline |
|-----------|-----------------|
| Java | 25 (development), 17+ (target) |
| Spring Boot | 4.1.x |
| Elasticsearch | 9.x |
| Elasticsearch Java Client | 9.x |

## Release Cadence

- MVP (`v0.1.0`): saat semua MVP AC terpenuhi
- Minor (`v0.2.0`, `v0.3.0`, ...): setiap 2-3 bulan
- Patch: sesuai kebutuhan (bug fixes, security)
