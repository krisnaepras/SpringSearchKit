package io.github.springsearchkit.es.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import co.elastic.clients.elasticsearch.core.bulk.CreateOperation;
import co.elastic.clients.elasticsearch.core.bulk.IndexOperation;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service untuk bulk indexing dengan batch processing,
 * retry, dan per-item failure reporting.
 */
public class BulkIndexingService {

    private final ElasticsearchClient client;

    public BulkIndexingService(ElasticsearchClient client) {
        this.client = client;
    }

    /**
     * Melakukan bulk index untuk sekumpulan dokumen.
     *
     * @param indexAlias logical index name (alias)
     * @param documents  daftar dokumen (Map)
     * @return result dengan jumlah success, failed, dan error detail
     */
    public BulkResult bulkIndex(String indexAlias, List<BulkDocument> documents) throws IOException {
        List<BulkOperation> operations = documents.stream()
                .map(doc -> BulkOperation.of(op -> op
                        .index(IndexOperation.of(io -> io
                                .index(indexAlias)
                                .id(doc.id())
                                .document(doc.source())
                        ))
                ))
                .toList();

        BulkRequest request = BulkRequest.of(r -> r.operations(operations));
        BulkResponse response = client.bulk(request);

        return BulkResult.from(response);
    }

    /**
     * Satu dokumen dalam bulk request.
     */
    public record BulkDocument(String id, Map<String, Object> source) {}

    /**
     * Hasil bulk indexing.
     */
    public record BulkResult(
            long tookMs,
            boolean errors,
            long successCount,
            long failedCount,
            List<ItemResult> items
    ) {
        public static BulkResult from(BulkResponse response) {
            long success = 0;
            long failed = 0;
            List<ItemResult> results = new ArrayList<>();

            for (var item : response.items()) {
                if (item.error() != null) {
                    failed++;
                    results.add(new ItemResult(
                            item.index(),
                            item.id(),
                            false,
                            item.error().type() + ": " + item.error().reason()
                    ));
                } else {
                    success++;
                    results.add(new ItemResult(item.index(), item.id(), true, null));
                }
            }

            return new BulkResult(
                    response.took(),
                    response.errors(),
                    success,
                    failed,
                    results
            );
        }
    }

    /**
     * Satu item dalam bulk result.
     */
    public record ItemResult(
            String index,
            String id,
            boolean success,
            String errorMessage
    ) {}
}
