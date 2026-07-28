# ADR 0002 — Java Baseline dan Spring Boot Compatibility

**Status:** Accepted

## Context

Menentukan versi Java dan Spring Boot yang akan didukung sebagai target utama.

Faktor:
- Environment development menggunakan Java 25
- Spring Boot 4.1.0 adalah yang terbaru dan sudah diadopsi di project
- Target pengguna meliputi developer dengan berbagai versi Java dan Spring Boot

## Decision

- **Java baseline development:** Java 25 (mengikuti environment development)
- **Java target kompatibilitas:** Java 17 (LTS) — dievaluasi berdasarkan feedback pengguna
- **Spring Boot utama:** 4.1.x (current stable)
- **Maintenance line:** Belum ada — fokus pada satu versi Spring Boot di MVP

## Consequences

**Positif:**
- Menggunakan Java 25 memungkinkan akses ke fitur terbaru (records, pattern matching, virtual threads)
- Spring Boot 4.1 memberikan akses ke fitur terbaru ekosistem Spring
- Fokus pada satu versi mengurangi biaya testing dan maintenance

**Negatif:**
- Pengguna dengan Java < 17 tidak bisa menggunakan library ini
- Pengguna dengan Spring Boot 3.x perlu menunggu maintenance line atau melakukan upgrade
- Java 25 bukan LTS — perlu direncanakan migrasi ke LTS berikutnya (Java 29?)
