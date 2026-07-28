package io.github.springsearchkit.es.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import java.io.IOException;
import java.util.Map;

/**
 * Service untuk operasi dokumen CRUD:
 * index (upsert), get by ID, delete by ID.
 */
public class DocumentService {

    private final ElasticsearchClient client;
    private final IndexRegistry registry;

    public DocumentService(ElasticsearchClient client, IndexRegistry registry) {
        this.client = client;
        this.registry = registry;
    }

    /**
     * Index (upsert) satu dokumen.
     *
     * @param indexAlias logical index name (alias)
     * @param documentId document ID
     * @param document   document source sebagai Map
     * @return IndexResponse dari Elasticsearch
     */
    public IndexResponse indexDocument(String indexAlias, String documentId, Map<String, Object> document)
            throws IOException {
        return client.index(r -> r
                .index(indexAlias)
                .id(documentId)
                .document(document)
        );
    }

    /**
     * Mendapatkan dokumen berdasarkan ID.
     *
     * @param indexAlias logical index name (alias)
     * @param documentId document ID
     * @return GetResponse dengan document sebagai Map
     */
    public GetResponse<Map> getDocument(String indexAlias, String documentId) throws IOException {
        return client.get(r -> r
                .index(indexAlias)
                .id(documentId)
                .routing(null)
                , Map.class
        );
    }

    /**
     * Menghapus dokumen berdasarkan ID.
     *
     * @param indexAlias logical index name (alias)
     * @param documentId document ID
     * @return DeleteResponse dari Elasticsearch
     */
    public DeleteResponse deleteDocument(String indexAlias, String documentId) throws IOException {
        return client.delete(r -> r
                .index(indexAlias)
                .id(documentId)
        );
    }

    /**
     * Cek apakah dokumen exists.
     */
    public boolean documentExists(String indexAlias, String documentId) throws IOException {
        return client.exists(r -> r
                .index(indexAlias)
                .id(documentId)
        ).value();
    }
}
