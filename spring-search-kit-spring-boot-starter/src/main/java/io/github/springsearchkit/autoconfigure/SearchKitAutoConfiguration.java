package io.github.springsearchkit.autoconfigure;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import io.github.springsearchkit.autoconfigure.health.SearchKitHealthIndicator;
import io.github.springsearchkit.autoconfigure.metrics.SearchKitMetricsBinder;
import io.github.springsearchkit.core.config.SearchKitProperties;
import io.github.springsearchkit.es.config.ElasticsearchClientConfig;
import io.github.springsearchkit.es.service.BulkIndexingService;
import io.github.springsearchkit.es.service.DocumentService;
import io.github.springsearchkit.es.service.IndexManagementService;
import io.github.springsearchkit.es.service.IndexRegistry;
import io.github.springsearchkit.es.service.ReindexService;
import io.github.springsearchkit.es.service.SearchService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Auto-configuration untuk SpringSearchKit.
 *
 * <p>Membaca {@link SearchKitProperties} dan menyediakan bean
 * untuk Elasticsearch client, service layer, dan health indicator.</p>
 */
@AutoConfiguration
@EnableConfigurationProperties(SearchKitProperties.class)
@ConditionalOnClass(ElasticsearchClient.class)
@ConditionalOnProperty(prefix = "spring-search-kit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SearchKitAutoConfiguration {

    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean
    @ConditionalOnClass(ElasticsearchClient.class)
    public ElasticsearchClient elasticsearchClient(SearchKitProperties properties) {
        return ElasticsearchClientConfig.createClient(properties.getElasticsearch());
    }

    @Bean
    @ConditionalOnMissingBean
    public SearchKitHealthIndicator searchKitHealthIndicator(ElasticsearchClient client) {
        return new SearchKitHealthIndicator(client);
    }

    @Bean
    @ConditionalOnMissingBean
    public SearchKitMetricsBinder searchKitMetricsBinder(
            io.micrometer.core.instrument.MeterRegistry meterRegistry) {
        return new SearchKitMetricsBinder(meterRegistry);
    }

    // ─────────────────────────────────────────────────────────────
    // Service beans
    // ─────────────────────────────────────────────────────────────

    @Bean
    @ConditionalOnMissingBean
    public IndexRegistry indexRegistry() {
        return new IndexRegistry();
    }

    @Bean
    @ConditionalOnMissingBean
    public IndexManagementService indexManagementService(
            ElasticsearchClient client, IndexRegistry registry, SearchKitProperties properties) {
        return new IndexManagementService(client, registry, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public DocumentService documentService(
            ElasticsearchClient client, IndexRegistry registry) {
        return new DocumentService(client, registry);
    }

    @Bean
    @ConditionalOnMissingBean
    public BulkIndexingService bulkIndexingService(ElasticsearchClient client) {
        return new BulkIndexingService(client);
    }

    @Bean
    @ConditionalOnMissingBean
    public SearchService searchService(
            ElasticsearchClient client, IndexRegistry registry, SearchKitProperties properties) {
        return new SearchService(client, registry, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public ReindexService reindexService(
            ElasticsearchClient client,
            IndexManagementService indexManagement,
            IndexRegistry registry) {
        return new ReindexService(client, indexManagement, registry);
    }
}
