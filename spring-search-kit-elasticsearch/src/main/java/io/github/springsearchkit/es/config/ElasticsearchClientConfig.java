package io.github.springsearchkit.es.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import co.elastic.clients.transport.rest5_client.low_level.Rest5ClientBuilder;
import io.github.springsearchkit.core.config.SearchKitProperties;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.core5.http.HttpHost;

import java.net.URI;
import java.util.concurrent.TimeUnit;

/**
 * Factory untuk membuat {@link ElasticsearchClient} dari konfigurasi
 * {@link SearchKitProperties.Elasticsearch}.
 *
 * <p>Menggunakan {@link Rest5Client} (Elasticsearch REST client berbasis
 * Apache HttpClient 5) sesuai ekosistem Spring Boot 4.x.</p>
 */
public final class ElasticsearchClientConfig {

    private ElasticsearchClientConfig() {}

    /**
     * Membuat ElasticsearchClient dari konfigurasi yang diberikan.
     *
     * @param esConfig konfigurasi Elasticsearch (URI, auth, timeout)
     * @return {@link ElasticsearchClient} yang siap digunakan
     */
    public static ElasticsearchClient createClient(SearchKitProperties.Elasticsearch esConfig) {
        HttpHost[] hosts = esConfig.getUris().stream()
                .map(uri -> {
                    try {
                        return HttpHost.create(uri);
                    } catch (Exception e) {
                        throw new IllegalArgumentException("Invalid Elasticsearch URI: " + uri, e);
                    }
                })
                .toArray(HttpHost[]::new);

        Rest5ClientBuilder builder = Rest5Client.builder(hosts);

        // Timeout
        int connectTimeout = Math.toIntExact(esConfig.getConnectionTimeout().toMillis());
        int socketTimeout = Math.toIntExact(esConfig.getSocketTimeout().toMillis());
        builder.setRequestConfigCallback(requestConfig ->
                requestConfig
                        .setConnectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                        .setResponseTimeout(socketTimeout, TimeUnit.MILLISECONDS)
        );

        // Basic auth
        if (esConfig.getUsername() != null && !esConfig.getUsername().isEmpty()) {
            BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(
                    new AuthScope(null, -1),
                    new UsernamePasswordCredentials(esConfig.getUsername(), esConfig.getPassword().toCharArray())
            );
            builder.setHttpClientConfigCallback(httpClient ->
                    httpClient.setDefaultCredentialsProvider(credentialsProvider)
            );
        }

        Rest5Client rest5Client = builder.build();
        Rest5ClientTransport transport = new Rest5ClientTransport(rest5Client, new JacksonJsonpMapper());

        return new ElasticsearchClient(transport);
    }
}
