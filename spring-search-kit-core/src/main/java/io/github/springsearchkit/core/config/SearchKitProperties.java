package io.github.springsearchkit.core.config;

import io.github.springsearchkit.core.model.DefaultOperator;
import io.github.springsearchkit.core.model.EmptyQueryBehavior;
import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.model.RefreshPolicy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Root configuration properties untuk SpringSearchKit.
 *
 * <p>Prefix: {@code spring-search-kit}
 *
 * <p>Sesuai PRD section 16 — semua opsi konfigurasi MVP.
 */
@ConfigurationProperties(prefix = "spring-search-kit")
@Validated
public class SearchKitProperties {

    private boolean enabled = true;

    @Valid
    private Elasticsearch elasticsearch = new Elasticsearch();

    @Valid
    private Api api = new Api();

    @Valid
    private Search search = new Search();

    @Valid
    private Indexing indexing = new Indexing();

    @Valid
    private Management management = new Management();

    @Valid
    private Map<String, IndexDefinition> indexes = new LinkedHashMap<>();

    // === Getters & Setters ===

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Elasticsearch getElasticsearch() { return elasticsearch; }
    public void setElasticsearch(Elasticsearch elasticsearch) { this.elasticsearch = elasticsearch; }

    public Api getApi() { return api; }
    public void setApi(Api api) { this.api = api; }

    public Search getSearch() { return search; }
    public void setSearch(Search search) { this.search = search; }

    public Indexing getIndexing() { return indexing; }
    public void setIndexing(Indexing indexing) { this.indexing = indexing; }

    public Management getManagement() { return management; }
    public void setManagement(Management management) { this.management = management; }

    public Map<String, IndexDefinition> getIndexes() { return indexes; }
    public void setIndexes(Map<String, IndexDefinition> indexes) { this.indexes = indexes; }

    // ─────────────────────────────────────────────────────────────
    // Nested configuration groups
    // ─────────────────────────────────────────────────────────────

    /**
     * Elasticsearch cluster connection.
     */
    public static class Elasticsearch {
        private List<String> uris = new ArrayList<>(List.of("http://localhost:9200"));
        private String username;
        private String password;
        private Duration connectionTimeout = Duration.ofSeconds(3);
        private Duration socketTimeout = Duration.ofSeconds(10);

        public List<String> getUris() { return uris; }
        public void setUris(List<String> uris) { this.uris = uris; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public Duration getConnectionTimeout() { return connectionTimeout; }
        public void setConnectionTimeout(Duration connectionTimeout) { this.connectionTimeout = connectionTimeout; }
        public Duration getSocketTimeout() { return socketTimeout; }
        public void setSocketTimeout(Duration socketTimeout) { this.socketTimeout = socketTimeout; }
    }

    /**
     * REST API configuration.
     */
    public static class Api {
        private boolean enabled = true;
        private String basePath = "/api/v1";
        private String maxRequestSize = "10MB";
        private boolean swaggerUiEnabled = true;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getBasePath() { return basePath; }
        public void setBasePath(String basePath) { this.basePath = basePath; }
        public String getMaxRequestSize() { return maxRequestSize; }
        public void setMaxRequestSize(String maxRequestSize) { this.maxRequestSize = maxRequestSize; }
        public boolean isSwaggerUiEnabled() { return swaggerUiEnabled; }
        public void setSwaggerUiEnabled(boolean swaggerUiEnabled) { this.swaggerUiEnabled = swaggerUiEnabled; }
    }

    /**
     * Search defaults.
     */
    public static class Search {
        @Positive
        private int defaultPageSize = 20;

        @Positive
        private int maxPageSize = 100;

        private EmptyQueryBehavior emptyQueryBehavior = EmptyQueryBehavior.MATCH_ALL;
        private DefaultOperator defaultOperator = DefaultOperator.AND;
        private Duration timeout = Duration.ofSeconds(2);

        public int getDefaultPageSize() { return defaultPageSize; }
        public void setDefaultPageSize(int defaultPageSize) { this.defaultPageSize = defaultPageSize; }
        public int getMaxPageSize() { return maxPageSize; }
        public void setMaxPageSize(int maxPageSize) { this.maxPageSize = maxPageSize; }
        public EmptyQueryBehavior getEmptyQueryBehavior() { return emptyQueryBehavior; }
        public void setEmptyQueryBehavior(EmptyQueryBehavior emptyQueryBehavior) { this.emptyQueryBehavior = emptyQueryBehavior; }
        public DefaultOperator getDefaultOperator() { return defaultOperator; }
        public void setDefaultOperator(DefaultOperator defaultOperator) { this.defaultOperator = defaultOperator; }
        public Duration getTimeout() { return timeout; }
        public void setTimeout(Duration timeout) { this.timeout = timeout; }
    }

    /**
     * Bulk indexing configuration.
     */
    public static class Indexing {
        @Positive
        private int batchSize = 500;

        @Positive
        private int maxConcurrency = 2;

        private int maxRetries = 3;
        private Duration initialBackoff = Duration.ofMillis(500);
        private RefreshPolicy refreshPolicy = RefreshPolicy.NONE;

        public int getBatchSize() { return batchSize; }
        public void setBatchSize(int batchSize) { this.batchSize = batchSize; }
        public int getMaxConcurrency() { return maxConcurrency; }
        public void setMaxConcurrency(int maxConcurrency) { this.maxConcurrency = maxConcurrency; }
        public int getMaxRetries() { return maxRetries; }
        public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }
        public Duration getInitialBackoff() { return initialBackoff; }
        public void setInitialBackoff(Duration initialBackoff) { this.initialBackoff = initialBackoff; }
        public RefreshPolicy getRefreshPolicy() { return refreshPolicy; }
        public void setRefreshPolicy(RefreshPolicy refreshPolicy) { this.refreshPolicy = refreshPolicy; }
    }

    /**
     * Management / security configuration.
     */
    public static class Management {
        private boolean destructiveOperationsEnabled = false;
        private boolean exposePhysicalIndexName = false;

        public boolean isDestructiveOperationsEnabled() { return destructiveOperationsEnabled; }
        public void setDestructiveOperationsEnabled(boolean destructiveOperationsEnabled) { this.destructiveOperationsEnabled = destructiveOperationsEnabled; }
        public boolean isExposePhysicalIndexName() { return exposePhysicalIndexName; }
        public void setExposePhysicalIndexName(boolean exposePhysicalIndexName) { this.exposePhysicalIndexName = exposePhysicalIndexName; }
    }
}
