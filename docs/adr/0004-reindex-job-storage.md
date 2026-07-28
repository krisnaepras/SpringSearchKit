# ADR 0004 — Reindex Job Storage

**Status:** Accepted

## Context

PRD §28.3: apakah reindex job disimpan di Elasticsearch, database embedded, atau memory?

## Decision

Gunakan in-memory storage untuk MVP.

## Consequences

- Job hilang saat restart — acceptable untuk MVP
- Sederhana, tidak perlu setup database tambahan
- ES system index akan diimplementasikan di versi berikutnya bila diperlukan
