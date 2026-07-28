package io.github.springsearchkit.test;

import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Helper untuk menjalankan Elasticsearch Testcontainer dalam integration test.
 *
 * <p>Contoh penggunaan:</p>
 * <pre>{@code
 * @Testcontainers
 * class MyIntegrationTest {
 *
 *     @Container
 *     static ElasticsearchTestContainer es = new ElasticsearchTestContainer();
 *
 *     @Test
 *     void test() {
 *         String url = es.getHttpUrl();
 *         // gunakan url untuk koneksi ke Elasticsearch
 *     }
 * }
 * }</pre>
 */
public class ElasticsearchTestContainer extends ElasticsearchContainer {

    private static final DockerImageName DEFAULT_IMAGE = DockerImageName
            .parse("elasticsearch:9.4.4")
            .asCompatibleSubstituteFor("docker.elastic.co/elasticsearch/elasticsearch");

    private static final int ELASTICSEARCH_PORT = 9200;

    public ElasticsearchTestContainer() {
        super(DEFAULT_IMAGE);
        withEnv("discovery.type", "single-node");
        withEnv("xpack.security.enabled", "false");
        withEnv("ES_JAVA_OPTS", "-Xms512m -Xmx512m");
        withExposedPorts(ELASTICSEARCH_PORT);
        withReuse(true);
    }

    /**
     * Mendapatkan URL HTTP untuk koneksi ke Elasticsearch container.
     *
     * @return URL dalam format {@code http://host:port}
     */
    public String getHttpUrl() {
        return "http://" + getHost() + ":" + getMappedPort(ELASTICSEARCH_PORT);
    }
}
