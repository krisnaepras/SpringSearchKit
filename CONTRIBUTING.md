# Contributing to SpringSearchKit

## Cara Berkontribusi

1. Fork repository
2. Buat branch: `git checkout -b feat/your-feature`
3. Commit perubahan
4. Push ke branch: `git push origin feat/your-feature`
5. Buat Pull Request

## Panduan

- Ikuti code style yang ada (Spotless terintegrasi di build)
- Tambahkan unit test untuk fitur baru
- Pastikan `./gradlew build` lulus sebelum PR
- Gunakan conventional commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`

## Development

```bash
# Build semua module
./gradlew build

# Jalankan standalone service
./gradlew :spring-search-kit-rest-api:bootRun

# Jalankan test
./gradlew test
```
