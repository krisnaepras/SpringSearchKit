# SpringSearchKit

**Open-source search infrastructure toolkit for Spring Boot applications.**

SpringSearchKit memudahkan developer menambahkan fitur pencarian berbasis Elasticsearch ke aplikasi Spring Boot tanpa membangun ulang komponen umum seperti query builder, filter, sorting, pagination, highlighting, bulk indexing, index versioning, dan reindexing.

Disediakan dalam dua bentuk:
1. **Spring Boot Starter** — dependency yang ditanam langsung ke aplikasi Java/Spring Boot
2. **Standalone Search Service** — REST API siap jalan melalui Docker

---

## Daftar Isi

- [Fitur](#fitur)
- [Quick Start](#quick-start)
- [Instalasi](#instalasi)
- [Konfigurasi](#konfigurasi)
- [REST API](#rest-api)
- [Java API](#java-api)
- [Best Practices](#best-practices)
- [Arsitektur](#arsitektur)
- [Development](#development)
- [FAQ](#faq)

---

## Fitur

### ✅ Tersedia di MVP (`v0.1.0`)

| Fitur | Detail |
|-------|--------|
| **Index Management** | Definisi index via YAML, mapping generation, alias management, strict mode |
| **Document CRUD** | Index/get/delete dokumen via REST API |
| **Bulk Indexing** | Batch indexing dengan per-item failure report |
| **Full-text Search** | Multi-field search dengan field boosting |
| **Filters** | Exact term, multi-value, numeric range |
| **Sort & Pagination** | Multi-field sort, offset-based pagination |
| **Highlighting** | Field-level highlighting, configurable pre/post tags |
| **Source Selection** | Include/exclude source fields |
| **Safe Reindex** | Versioned index, atomic alias switch, no auto-delete |
| **Health Check** | Elasticsearch connectivity (UP/DOWN/UNAUTHORIZED) |
| **Metrics** | Micrometer metrics via Actuator |
| **OpenAPI** | Swagger UI dokumentasi API |
| **Observability** | Health, info, metrics endpoints |

### 📋 Roadmap

| Version | Fokus |
|---------|-------|
| `v0.2.0` | Autocomplete, facets, synonyms |
| `v0.3.0` | JDBC connector, scheduled sync |
| `v0.4.0` | Search analytics, click tracking |
| `v0.5.0` | Hybrid search (vector + keyword) |
| `v1.0.0` | Stable public API |

---

## Quick Start

### Prasyarat

- Java 25+
- Docker (untuk Elasticsearch)
- Gradle 9.x (atau gunakan `./gradlew`)

### 1. Jalankan Elasticsearch

```bash
docker run -d --name es-dev \
  -p 9200:9200 \
  -e "discovery.type=single-node" \
  -e "xpack.security.enabled=false" \
  -m 1g \
  elasticsearch:9.4.4
```

### 2. Clone dan Build

```bash
git clone https://github.com/springsearchkit/spring-search-kit.git
cd spring-search-kit
./gradlew build
```

### 3. Jalankan Standalone Service

```bash
./gradlew :spring-search-kit-rest-api:bootRun
```

### 4. Coba API

```bash
# Cek health
curl http://localhost:8080/actuator/health

# Buat index
curl -X POST http://localhost:8080/management/search-kit/indexes/products \
  -H 'Content-Type: application/json' \
  -d '{
    "logicalName": "products",
    "alias": "products",
    "version": 1,
    "shards": 1,
    "replicas": 0,
    "fields": {
      "name": { "type": "TEXT", "searchable": true, "boost": 3.0 },
      "description": { "type": "TEXT", "searchable": true },
      "category": { "type": "KEYWORD", "filterable": true },
      "price": { "type": "DOUBLE", "filterable": true, "sortable": true }
    }
  }'

# Index dokumen
curl -X PUT http://localhost:8080/api/v1/indexes/products/documents/1 \
  -H 'Content-Type: application/json' \
  -d '{"name": "Mechanical Keyboard", "description": "Hot-swappable mechanical keyboard", "category": "accessories", "price": 89.99}'

# Search
curl -X POST http://localhost:8080/api/v1/indexes/products/_search \
  -H 'Content-Type: application/json' \
  -d '{
    "query": "mechanical keyboard",
    "searchFields": ["name", "description"],
    "page": 0,
    "size": 20
  }'
```

### Docker Compose (Standalone + ES)

```bash
cd deployment/docker-compose
docker compose up -d
# Tunggu ~30 detik, lalu:
curl http://localhost:8080/actuator/health
```

---

## Instalasi

### Spring Boot Starter

**Gradle:**

```kotlin
dependencyManagement {
    imports {
        mavenBom("io.github.springsearchkit:spring-search-kit-bom:0.1.0")
    }
}

dependencies {
    implementation("io.github.springsearchkit:spring-search-kit-spring-boot-starter")
}
```

**Maven:**

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.github.springsearchkit</groupId>
            <artifactId>spring-search-kit-bom</artifactId>
            <version>0.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>io.github.springsearchkit</groupId>
        <artifactId>spring-search-kit-spring-boot-starter</artifactId>
    </dependency>
</dependencies>
```

### Standalone Service (Docker)

```bash
docker pull ghcr.io/springsearchkit/spring-search-kit:0.1.0
docker run -p 8080:8080 -e "SPRING_SEARCH_KIT_ELASTICSEARCH_URIS=http://host.docker.internal:9200" ghcr.io/springsearchkit/spring-search-kit:0.1.0
```

---

## Konfigurasi

### application.yaml

```yaml
spring-search-kit:
  enabled: true                                    # Global enable/disable

  elasticsearch:
    uris:                                          # Elasticsearch node URLs
      - http://localhost:9200
    username: ${ELASTICSEARCH_USERNAME:}            # Basic auth (opsional)
    password: ${ELASTICSEARCH_PASSWORD:}            # Basic auth (opsional)
    connection-timeout: 3s                          # Koneksi timeout
    socket-timeout: 10s                             # Socket timeout

  api:
    enabled: true                                   # API enable/disable
    base-path: /api/v1                              # Base path public API
    max-request-size: 10MB                          # Max request size
    swagger-ui-enabled: true                        # Swagger UI

  search:
    default-page-size: 20                           # Default page size
    max-page-size: 100                              # Max page size
    empty-query-behavior: match-all                 # match-all / invalid-request
    default-operator: and                           # and / or
    timeout: 2s                                     # Search timeout

  indexing:
    batch-size: 500                                 # Bulk batch size
    max-concurrency: 2                              # Max concurrent bulk requests
    max-retries: 3                                  # Max retries
    initial-backoff: 500ms                          # Initial retry backoff
    refresh-policy: none                            # none / immediate / wait-for

  management:
    destructive-operations-enabled: false            # Enable delete operations
    expose-physical-index-name: false                # Expose physical index name

  indexes:                                          # Index definitions
    products:                                        # Logical index name
      alias: products
      version: 1
      shards: 1
      replicas: 0
      strict: true                                   # Strict mapping mode
      fields:
        name:
          type: text
          searchable: true
          boost: 3.0
        category:
          type: keyword
          filterable: true
```

### Environment Variables

Semua properti dapat dikonfigurasi via environment variables:

```bash
SPRING_SEARCH_KIT_ELASTICSEARCH_URIS=http://elasticsearch:9200
SPRING_SEARCH_KIT_ELASTICSEARCH_USERNAME=admin
SPRING_SEARCH_KIT_ELASTICSEARCH_PASSWORD=secret
```

---

## REST API

### Document API

| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| `PUT` | `/api/v1/indexes/{index}/documents/{id}` | Create or replace document |
| `GET` | `/api/v1/indexes/{index}/documents/{id}` | Get document by ID |
| `DELETE` | `/api/v1/indexes/{index}/documents/{id}` | Delete document |
| `POST` | `/api/v1/indexes/{index}/documents/_bulk` | Bulk index documents |

### Search API

| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| `POST` | `/api/v1/indexes/{index}/_search` | Execute search |

### Management API

| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| `GET` | `/management/search-kit/indexes` | List managed indexes |
| `POST` | `/management/search-kit/indexes/{index}` | Create physical index + alias |
| `GET` | `/management/search-kit/indexes/{index}/mapping` | Inspect mapping |
| `POST` | `/management/search-kit/indexes/{index}/reindex` | Start reindex |
| `GET` | `/management/search-kit/reindex-jobs/{jobId}` | Get reindex status |
| `POST` | `/management/search-kit/reindex-jobs/{jobId}/switch` | Atomic alias switch |
| `GET` | `/management/search-kit/reindex-jobs` | List reindex jobs |

### Actuator

| Endpoint | Deskripsi |
|----------|-----------|
| `GET` | `/actuator/health` | Health check |
| `GET` | `/actuator/info` | Application info + version |

### Search Request Contoh

```json
{
  "query": "mechanical keyboard",
  "searchFields": ["name", "description"],
  "filters": {
    "category": ["accessories"],
    "brand": ["ExampleBrand"]
  },
  "ranges": {
    "price": { "gte": 50, "lte": 150 }
  },
  "sort": [{ "field": "price", "direction": "ASC" }],
  "page": 0,
  "size": 20,
  "highlight": {
    "enabled": true,
    "fields": ["name", "description"]
  },
  "sourceIncludes": ["name", "category", "price"],
  "sourceExcludes": []
}
```

### Search Response

```json
{
  "tookMs": 18,
  "totalHits": 42,
  "page": 0,
  "size": 20,
  "items": [
    {
      "id": "prd-1001",
      "score": 8.41,
      "source": {
        "name": "Mechanical Keyboard",
        "category": "accessories",
        "price": 89.99
      },
      "highlights": {
        "name": ["<em>Mechanical</em> Keyboard"]
      }
    }
  ]
}
```

---

## Java API

### SearchKitClient (Spring Boot Starter)

Jika menggunakan starter, inject `SearchService` langsung:

```java
@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final SearchService searchService;

    public SearchResult search(String keyword, String category, int page) {
        SearchQuery query = SearchQuery.builder()
                .query(keyword)
                .searchFields(List.of("name", "description"))
                .filter("category", List.of(category))
                .page(page)
                .size(20)
                .highlight(true, List.of("name", "description"))
                .build();

        return searchService.search("products", query);
    }
}
```

### Index Management

```java
@Component
public class IndexSetup {

    private final IndexManagementService indexManagement;

    public void createProductIndex() {
        IndexDefinition def = new IndexDefinition("products", "products");
        def.setVersion(1);
        def.setShards(1);
        def.setReplicas(0);

        FieldDefinition nameField = new FieldDefinition("name", FieldType.TEXT);
        nameField.setSearchable(true);
        nameField.setBoost(3.0);

        FieldDefinition priceField = new FieldDefinition("price", FieldType.DOUBLE);
        priceField.setFilterable(true);
        priceField.setSortable(true);

        def.getFields().put("name", nameField);
        def.getFields().put("price", priceField);

        indexManagement.createIndex(def);
    }
}
```

---

## Best Practices

### 1. Index Design

- **Satu logical index per domain entity.** Contoh: `products`, `articles`, `orders`
- **Version index untuk schema changes.** Setiap perubahan mapping → increment version → reindex
- **Gunakan `strict: true`** untuk mencegah field tak terduga masuk ke index
- **Field capability yang minimal.** Hanya set `searchable`/`filterable`/`sortable` jika memang diperlukan

### 2. Search Optimization

- **Batasi `searchFields`** hanya pada field yang relevan untuk full-text search
- **Gunakan `sourceIncludes`** untuk mengurangi payload response
- **Set `max-page-size`** sesuai use case (default 100)
- **Gunakan sorting yang indexed** (field dengan `sortable: true`)

### 3. Bulk Indexing

- **Batch size 500-1000** adalah sweet spot untuk kebanyakan kasus
- **Gunakan streaming** untuk dataset besar (NDJSON support planned)
- **Monitor failure rate** via metrics (`bulk_item_failure_count`)

### 4. Reindex Strategy

- **Selalu test di environment staging** sebelum production reindex
- **Gunakan explicit alias switch** (jangan auto-switch)
- **Old index retention** — jangan hapus sampai yakin reindex sukses
- **Smoke query** setelah switch sebelum old index dihapus

### 5. Security

- **Gunakan environment variables** untuk credentials (jangan hardcode)
- **Matikan destructive operations** di production (`destructive-operations-enabled: false`)
- **Matikan Swagger UI** di production (`swagger-ui-enabled: false`)
- **Gunakan network policy** untuk akses ke Elasticsearch

### 6. Production Checklist

- [ ] Elasticsearch cluster production-ready (bukan single-node)
- [ ] TLS enabled untuk koneksi Elasticsearch
- [ ] Authentication untuk REST API
- [ ] Resource limits untuk Docker container
- [ ] Monitoring via Actuator metrics
- [ ] Backup strategy untuk Elasticsearch
- [ ] Logging ke centralized log system

---

## Arsitektur

```
spring-search-kit/
├── spring-search-kit-core/           # Domain model, interfaces, validation
├── spring-search-kit-elasticsearch/  # ES client, query builders, services
├── spring-search-kit-spring-boot-starter/  # Auto-config, health, metrics
├── spring-search-kit-rest-api/       # REST controllers, DTOs, error handling
├── spring-search-kit-test-support/   # Testcontainers helpers
├── spring-search-kit-bom/            # Maven BOM
└── spring-search-kit-examples/       # Example applications
```

### Dependency Direction

```
core ← elasticsearch ← starter ← rest-api
                    ← test-support
```

### Alur Request

```
Client → REST API / Java API
           → IndexRegistry (validasi)
           → Service Layer (IndexManagementService, DocumentService, SearchService, etc.)
           → ElasticsearchClient
           → Elasticsearch Cluster
```

---

## Development

### Build

```bash
# Full build (compile, test, check)
./gradlew build

# Compile single module
./gradlew :spring-search-kit-core:compileJava

# Run tests
./gradlew test

# Run standalone service
./gradlew :spring-search-kit-rest-api:bootRun
```

### Module Spesifik

```bash
# Build hanya module tertentu
./gradlew :spring-search-kit-elasticsearch:build
```

### Code Style

Spotless terintegrasi dengan build untuk menjaga konsistensi kode:

```bash
./gradlew spotlessApply   # Format kode otomatis
```

### Testing

```bash
# Unit test
./gradlew test

# Integration test (butuh Docker untuk Testcontainers)
./gradlew integrationTest
```

---

## FAQ

### Q: Apakah SpringSearchKit menggantikan database utama?

**Tidak.** Database utama tetap menjadi source of truth. SpringSearchKit adalah search layer di atas Elasticsearch.

### Q: Elasticsearch versi berapa yang didukung?

Elasticsearch 9.x. Lihat compatibility matrix di release notes.

### Q: Apakah SpringSearchKit mendukung OpenSearch?

Belum. Dukungan OpenSearch direncanakan setelah `v1.0.0`.

### Q: Bagaimana cara migration dari Elasticsearch versi lama?

Gunakan reindex feature SpringSearchKit untuk migrasi index. Upgrade client dengan mengubah dependency version.

### Q: Apakah bisa digunakan tanpa Spring Boot?

Untuk Java API, minimal perlu konfigurasi manual `ElasticsearchClient`. REST API bisa digunakan dari bahasa apapun.

### Q: Bagaimana cara kontribusi?

Lihat [CONTRIBUTING.md](./CONTRIBUTING.md) untuk panduan kontribusi.

---

## License

Apache License 2.0 — lihat [LICENSE](./LICENSE) untuk detail.

---

*Dokumentasi ini untuk SpringSearchKit `v0.1.0` — lihat [docs/versioning.md](./docs/versioning.md) untuk kebijakan versioning.*
