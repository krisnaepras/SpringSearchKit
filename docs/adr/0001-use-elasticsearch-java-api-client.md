# ADR 0001 — Elasticsearch Java API Client sebagai Implementation Core

**Status:** Accepted

## Context

SpringSearchKit perlu berkomunikasi dengan Elasticsearch. Dua opsi utama:

1. **Spring Data Elasticsearch** — Repository abstraction, template, query derivation
2. **Elasticsearch Java API Client** — Official client dari Elastic, tanpa abstraction layer Spring

Pertimbangan:
- Spring Data Elasticsearch menambahkan layer abstraction yang bisa menyulitkan debugging (PRD prinsip #7)
- Elasticsearch Java API Client adalah first-class citizen di ekosistem Elasticsearch
- Starter tetap bisa menyediakan high-level API tanpa harus menggunakan Spring Data Elasticsearch

## Decision

Gunakan **Elasticsearch Java API Client** sebagai implementation core (`spring-search-kit-elasticsearch`).

Spring Data Elasticsearch hanya digunakan sebagai opsi tambahan jika dibutuhkan di masa depan.

## Consequences

**Positif:**
- Kontrol penuh atas query yang dikirim ke Elasticsearch
- Debugging lebih mudah (tidak ada proxy/repository magic)
- Update client lebih predictable (mengikuti release Elasticsearch)
- Lebih ringan (tanpa overhead Spring Data repository infrastructure)

**Negatif:**
- Tidak bisa memanfaatkan Spring Data Elasticsearch features (query derivation, etc.)
- Perlu build query secara manual menggunakan DSL client
- Pengguna yang terbiasa dengan Spring Data perlu belajar API baru
