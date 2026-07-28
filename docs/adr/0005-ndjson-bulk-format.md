# ADR 0005 — NDJSON Bulk Format

**Status:** Accepted

## Context

PRD §28.4: format NDJSON bulk API agar mudah digunakan dan kompatibel dengan streaming.

## Decision

Gunakan JSON array untuk MVP. NDJSON streaming akan ditambahkan di versi berikutnya.

## Consequences

- Lebih mudah diimplementasikan di sisi client (tidak perlu encoding NDJSON)
- Semua data termuat di memory — perlu streaming untuk dataset besar
- NDJSON akan didukung setelah MVP
