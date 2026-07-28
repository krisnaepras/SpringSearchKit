# ADR 0003 — YAML Index Configuration

**Status:** Accepted

## Context

PRD §28.2: apakah konfigurasi index hanya melalui YAML atau juga annotation-based?

## Decision

Gunakan YAML configuration untuk MVP. Annotation processor tidak diperlukan pada tahap ini.

## Consequences

- YAML lebih mudah dibaca dan diedit tanpa kompilasi
- Annotation processor menambah kompleksitas build
- Programmatic configuration tetap didukung via `IndexDefinition` builder
