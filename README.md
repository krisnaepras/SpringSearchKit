# SpringSearchKit

[![CI](https://github.com/krisnaepras/SpringSearchKit/actions/workflows/ci.yml/badge.svg)](https://github.com/krisnaepras/SpringSearchKit/actions/workflows/ci.yml)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-25%2B-orange)](https://jdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen)](https://spring.io/projects/spring-boot)
[![Elasticsearch](https://img.shields.io/badge/Elasticsearch-9.4.2-success)](https://www.elastic.co/elasticsearch/)
[![GitHub Release](https://img.shields.io/github/v/release/krisnaepras/SpringSearchKit)](https://github.com/krisnaepras/SpringSearchKit/releases)

**SpringSearchKit** adalah Spring Boot Starter yang menyediakan search infrastructure berbasis Elasticsearch — tanpa harus membangun query builder, filter, sorting, pagination, highlighting, bulk indexing, dan reindexing dari awal.

Tersedia dalam dua bentuk:
- **Spring Boot Starter** — tanam langsung ke aplikasi Spring Boot
- **Standalone Service** — REST API siap jalan via Docker

---

## Fitur

- ✨ **Index Management** — definisi index via YAML, mapping generation, alias, strict mode
- 📄 **Document CRUD** — index/get/delete via REST atau Java API
- 📦 **Bulk Indexing** — batch dengan per-item failure report
- 🔍 **Full-text Search** — multi-match, field boosting, fuzzy matching
- 🎯 **Filters & Ranges** — term, multi-value, numeric range
- 📊 **Sort & Pagination** — multi-field sort, offset pagination
- 🖍️ **Highlighting** — field-level, configurable pre/post tags
- 🔄 **Safe Reindex** — versioned index, atomic alias switch, tanpa downtime
- ❤️ **Health & Metrics** — Actuator health check, Micrometer metrics
- 📖 **OpenAPI** — Swagger UI dokumentasi API

---

## Quick Start

### 1. Tambahkan dependency

> ⚠️ **Pre-release**: `v0.1.0` masih dalam pengembangan. Untuk menggunakan, tambahkan repository JitPack.

**Gradle Kotlin DSL:**

```kotlin
repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.krisnaepras:SpringSearchKit:0.1.0")
}
```

**Maven:**

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.krisnaepras</groupId>
    <artifactId>SpringSearchKit</artifactId>
    <version>0.1.0</version>
</dependency>
```

> 📦 Setelah rilis resmi, cukup dari Maven Central tanpa repository tambahan.

### 2. Jalankan Elasticsearch

```bash
docker run -d --name es-dev -p 9200:9200 \
  -e "discovery.type=single-node" \
  -e "xpack.security.enabled=false" \
  -m 1g \
  elasticsearch:9.4.4
```

### 3. Konfigurasi `application.yaml`

```yaml
spring-search-kit:
  elasticsearch:
    uris: http://localhost:9200
  indexes:
    products:
      alias: products
      version: 1
      fields:
        name:
          type: text
          searchable: true
          boost: 3.0
        description:
          type: text
          searchable: true
        category:
          type: keyword
          filterable: true
        price:
          type: double
          filterable: true
          sortable: true
```

### 4. Gunakan di aplikasi

```java
@Service
public class ProductSearchService {

    private final SearchService searchService;

    public ProductSearchService(SearchService searchService) {
        this.searchService = searchService;
    }

    public SearchResult search(String keyword, String category, int page) {
        SearchQuery query = SearchQuery.builder()
                .query(keyword)
                .searchFields(List.of("name", "description"))
                .filter("category", List.of(category))
                .page(page)
                .size(20)
                .build();

        return searchService.search("products", query);
    }
}
```

> Setelah konfigurasi, semua bean (`ElasticsearchClient`, `SearchService`, `DocumentService`, dll.) otomatis tersedia untuk di-inject.

---

## Dokumentasi Lengkap

| Topik | Link |
|-------|------|
| Konfigurasi properti | [Konfigurasi](#konfigurasi) |
| REST API Reference | [REST API](#rest-api) |
| Java API Examples | [Java API](#java-api) |
| Contoh aplikasi | [spring-search-kit-examples/product-catalog/](spring-search-kit-examples/product-catalog/) |
| Kebijakan versioning | [docs/versioning.md](docs/versioning.md) |

---

## Konfigurasi

```yaml
spring-search-kit:
  enabled: true                                      # Global enable/disable

  elasticsearch:
    uris:                                            # Elasticsearch node URLs
      - http://localhost:9200
    username: ${ELASTICSEARCH_USERNAME:}              # Basic auth
    password: ${ELASTICSEARCH_PASSWORD:}              # Basic auth
    connection-timeout: 3s                            # Koneksi timeout
    socket-timeout: 10s                               # Socket timeout

  api:
    enabled: true                                     # REST API enable/disable
    base-path: /api/v1                                # Base path
    max-request-size: 10MB                            # Max request size
    swagger-ui-enabled: true                          # Swagger UI

  search:
    default-page-size: 20                             # Default page size
    max-page-size: 100                                # Max page size
    empty-query-behavior: match-all                   # match-all / invalid-request
    timeout: 2s                                       # Search timeout

  indexing:
    batch-size: 500                                   # Bulk batch size
    max-concurrency: 2                                # Max concurrency
    max-retries: 3                                    # Max retries
    initial-backoff: 500ms                            # Retry backoff
    refresh-policy: none                              # none / immediate / wait-for

  management:
    destructive-operations-enabled: false             # Enable delete operations
    expose-physical-index-name: false                 # Expose physical index name
```

Semua properti dapat dikonfigurasi via environment variable:

```bash
SPRING_SEARCH_KIT_ELASTICSEARCH_URIS=http://elasticsearch:9200
SPRING_SEARCH_KIT_ELASTICSEARCH_USERNAME=admin
SPRING_SEARCH_KIT_ELASTICSEARCH_PASSWORD=secret
```

---

## REST API

### Document API

```
PUT    /api/v1/indexes/{index}/documents/{id}    → Index/upsert document
GET    /api/v1/indexes/{index}/documents/{id}    → Get document
DELETE /api/v1/indexes/{index}/documents/{id}    → Delete document
POST   /api/v1/indexes/{index}/documents/_bulk   → Bulk index
```

### Search API

```
POST   /api/v1/indexes/{index}/_search           → Search
```

Contoh request:

```json
{
  "query": "mechanical keyboard",
  "searchFields": ["name", "description"],
  "filters": { "category": ["accessories"] },
  "ranges": { "price": { "gte": 50, "lte": 150 } },
  "sort": [{ "field": "price", "direction": "ASC" }],
  "page": 0,
  "size": 20,
  "highlight": { "enabled": true, "fields": ["name", "description"] }
}
```

### Management API

```
POST   /management/search-kit/indexes/{index}           → Create index
GET    /management/search-kit/indexes                   → List indexes
GET    /management/search-kit/indexes/{index}/mapping    → Get mapping
POST   /management/search-kit/indexes/{index}/reindex   → Start reindex
GET    /management/search-kit/reindex-jobs/{jobId}      → Reindex status
POST   /management/search-kit/reindex-jobs/{jobId}/switch → Alias switch
```

### Actuator

```
GET    /actuator/health    → Health check
GET    /actuator/info      → Version info
```

---

## Java API

Setelah starter ditambahkan, semua bean siap di-inject:

| Bean | Kegunaan |
|------|----------|
| `SearchService` | Search dengan query, filter, sort, pagination |
| `DocumentService` | Document CRUD (index/get/delete) |
| `BulkIndexingService` | Bulk indexing |
| `IndexManagementService` | Index lifecycle management |
| `ReindexService` | Safe reindex workflow |
| `ElasticsearchClient` | Elasticsearch Java API Client (langsung) |

Contoh:

```java
@Service
public class OrderSearchService {

    private final SearchService searchService;
    private final DocumentService documentService;

    public OrderSearchService(SearchService searchService, DocumentService documentService) {
        this.searchService = searchService;
        this.documentService = documentService;
    }

    // Index pesanan baru
    public void indexOrder(Order order) {
        documentService.indexDocument("orders", order.getId(), Map.of(
            "orderNumber", order.getOrderNumber(),
            "customerName", order.getCustomerName(),
            "status", order.getStatus(),
            "totalAmount", order.getTotalAmount()
        ));
    }

    // Search pesanan
    public SearchResult searchOrders(String keyword, String status, int page) {
        SearchQuery query = SearchQuery.builder()
                .query(keyword)
                .searchFields(List.of("orderNumber", "customerName"))
                .filter("status", status != null ? List.of(status) : null)
                .page(page)
                .size(20)
                .build();
        return searchService.search("orders", query);
    }
}
```

---

## Contoh Aplikasi

Lihat [spring-search-kit-examples/product-catalog/](spring-search-kit-examples/product-catalog/) untuk contoh aplikasi lengkap dengan konfigurasi index dan search produk.

---

## Build dari Source

```bash
# Prasyarat: Java 25+, Docker (untuk test)

./gradlew build                    # Full build
./gradlew :spring-search-kit-rest-api:bootRun  # Jalankan standalone service
./gradlew test                     # Jalankan test
```

---

## Lisensi

Apache License 2.0 — lihat [LICENSE](LICENSE).

---

*SpringSearchKit v0.1.0 — [docs/versioning.md](docs/versioning.md)*
