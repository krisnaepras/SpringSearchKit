package io.github.springsearchkit.autoconfigure.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Metrics binder untuk search dan indexing operations.
 *
 * <p>Menyediakan Micrometer metrics untuk observability (NFR-04).
 */
public class SearchKitMetricsBinder {

    private final MeterRegistry meterRegistry;

    private final AtomicLong searchCount = new AtomicLong(0);
    private final AtomicLong errorCount = new AtomicLong(0);
    private final AtomicLong zeroResultCount = new AtomicLong(0);
    private final AtomicLong indexCount = new AtomicLong(0);
    private final AtomicLong bulkItemCount = new AtomicLong(0);
    private final AtomicLong bulkFailureCount = new AtomicLong(0);

    public SearchKitMetricsBinder(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        registerMetrics();
    }

    private void registerMetrics() {
        meterRegistry.gauge("spring.searchkit.search.total", searchCount);
        meterRegistry.gauge("spring.searchkit.search.errors", errorCount);
        meterRegistry.gauge("spring.searchkit.search.zero_result", zeroResultCount);
        meterRegistry.gauge("spring.searchkit.indexing.total", indexCount);
        meterRegistry.gauge("spring.searchkit.bulk.items", bulkItemCount);
        meterRegistry.gauge("spring.searchkit.bulk.failures", bulkFailureCount);
    }

    public void recordSearch(long tookMs, long totalHits) {
        searchCount.incrementAndGet();
        meterRegistry.timer("spring.searchkit.search.duration")
                .record(tookMs, TimeUnit.MILLISECONDS);
        if (totalHits == 0) {
            zeroResultCount.incrementAndGet();
        }
    }

    public void recordSearchError() {
        errorCount.incrementAndGet();
    }

    public void recordIndex() {
        indexCount.incrementAndGet();
    }

    public void recordBulkItems(long success, long failures) {
        bulkItemCount.addAndGet(success + failures);
        bulkFailureCount.addAndGet(failures);
    }
}
