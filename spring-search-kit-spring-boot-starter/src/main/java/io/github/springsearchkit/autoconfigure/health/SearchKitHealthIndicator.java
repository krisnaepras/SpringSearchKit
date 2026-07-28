package io.github.springsearchkit.autoconfigure.health;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;

import java.io.IOException;

/**
 * Health indicator yang mengecek konektivitas Elasticsearch cluster.
 *
 * <p>Membedakan tiga status sesuai PRD FR-01:</p>
 * <ul>
 *   <li><strong>UP</strong> — cluster reachable dan merespon ping</li>
 *   <li><strong>DOWN</strong> — cluster unreachable (connection refused, timeout)</li>
 *   <li><strong>UNAUTHORIZED</strong> — cluster reachable tapi auth gagal</li>
 * </ul>
 */
public class SearchKitHealthIndicator implements HealthIndicator {

    private final ElasticsearchClient client;

    public SearchKitHealthIndicator(ElasticsearchClient client) {
        this.client = client;
    }

    @Override
    public Health health() {
        try {
            var pingResponse = client.ping();
            return Health.up().build();
        } catch (IOException e) {
            String message = e.getMessage();
            if (message != null && (message.contains("401") || message.contains("Unauthorized"))) {
                return Health.status("UNAUTHORIZED")
                        .withDetail("reason", "Authentication failed")
                        .build();
            }
            return Health.down(e).build();
        }
    }
}
