package io.github.springsearchkit.autoconfigure;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import io.github.springsearchkit.autoconfigure.health.SearchKitHealthIndicator;
import io.github.springsearchkit.core.config.SearchKitProperties;
import io.github.springsearchkit.es.config.ElasticsearchClientConfig;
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
 * {@link ElasticsearchClient} serta {@link SearchKitHealthIndicator}.</p>
 */
@AutoConfiguration
@EnableConfigurationProperties(SearchKitProperties.class)
@ConditionalOnProperty(prefix = "spring-search-kit", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SearchKitAutoConfiguration {

    @Bean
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
}
