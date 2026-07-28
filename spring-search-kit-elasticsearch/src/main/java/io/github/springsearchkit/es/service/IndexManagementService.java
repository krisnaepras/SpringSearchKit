package io.github.springsearchkit.es.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.mapping.DynamicMapping;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch._types.mapping.TypeMapping;
import co.elastic.clients.elasticsearch.indices.*;
import io.github.springsearchkit.core.config.SearchKitProperties;
import io.github.springsearchkit.core.model.FieldDefinition;
import io.github.springsearchkit.core.model.FieldType;
import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.model.IndexStatus;
import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service untuk management index lifecycle:
 * create, mapping, alias, inspect, delete.
 */
public class IndexManagementService {

    private final ElasticsearchClient client;
    private final IndexRegistry registry;
    private final SearchKitProperties properties;

    public IndexManagementService(ElasticsearchClient client, IndexRegistry registry, SearchKitProperties properties) {
        this.client = client;
        this.registry = registry;
        this.properties = properties;
    }

    /**
     * Membuat physical index dari definisi, termasuk mapping dan settings.
     *
     * @param definition definisi index
     * @return physical index name yang dibuat
     */
    public String createIndex(IndexDefinition definition) throws IOException {
        String physicalName = definition.physicalName();

        CreateIndexRequest request = CreateIndexRequest.of(r -> {
            r.index(physicalName)
                    .settings(s -> s
                            .numberOfShards(String.valueOf(definition.getShards()))
                            .numberOfReplicas(String.valueOf(definition.getReplicas()))
                    )
                    .mappings(buildMapping(definition));

            if (definition.isStrict()) {
                r.mappings(m -> m.dynamic(DynamicMapping.Strict));
            }

            return r;
        });

        client.indices().create(request);
        definition.setStatus(IndexStatus.ACTIVE);
        definition.setCreatedAt(Instant.now());
        registry.register(definition);

        // Setup alias
        putAlias(definition.getAlias(), physicalName);

        return physicalName;
    }

    /**
     * Membuat alias untuk physical index.
     */
    public void putAlias(String alias, String physicalIndex) throws IOException {
        PutAliasRequest request = PutAliasRequest.of(r ->
                r.index(physicalIndex).name(alias)
        );
        client.indices().putAlias(request);
    }

    /**
     * Menghapus alias dari physical index.
     */
    public void deleteAlias(String alias, String physicalIndex) throws IOException {
        DeleteAliasRequest request = DeleteAliasRequest.of(r ->
                r.index(physicalIndex).name(alias)
        );
        client.indices().deleteAlias(request);
    }

    /**
     * Mengecek apakah index fisik sudah ada di Elasticsearch.
     */
    public boolean indexExists(String physicalIndex) throws IOException {
        return client.indices().exists(r -> r.index(physicalIndex)).value();
    }

    /**
     * Mendapatkan mapping dari physical index.
     */
    public GetMappingResponse getMapping(String physicalIndex) throws IOException {
        return client.indices().getMapping(r -> r.index(physicalIndex));
    }

    /**
     * Mendapatkan settings dari physical index.
     */
    public GetIndicesSettingsResponse getSettings(String physicalIndex) throws IOException {
        return client.indices().getSettings(r -> r.index(physicalIndex));
    }

    /**
     * Mendapatkan alias untuk physical index.
     */
    public GetAliasResponse getAliases(String physicalIndex) throws IOException {
        return client.indices().getAlias(r -> r.index(physicalIndex));
    }

    /**
     * Menghapus physical index dengan safeguard.
     * (FR-03: delete index tidak tersedia melalui public endpoint secara default)
     */
    public void deleteIndex(String physicalIndex) throws IOException {
        if (!properties.getManagement().isDestructiveOperationsEnabled()) {
            throw new IllegalStateException(
                    "Destructive operations are disabled. Set 'spring-search-kit.management.destructive-operations-enabled=true' to enable.");
        }
        DeleteIndexRequest request = DeleteIndexRequest.of(r -> r.index(physicalIndex));
        client.indices().delete(request);
    }

    /**
     * Daftar semua managed index dari registry.
     */
    public List<IndexDefinition> listManagedIndexes() {
        return List.copyOf(registry.list());
    }

    // ─────────────────────────────────────────────────────────────
    // Mapping generation
    // ─────────────────────────────────────────────────────────────

    /**
     * Membangun mapping Elasticsearch dari definisi field.
     */
    private TypeMapping buildMapping(IndexDefinition definition) {
        Map<String, Property> properties = new HashMap<>();

        for (FieldDefinition field : definition.getFields().values()) {
            properties.put(field.getName(), buildProperty(field));
        }

        return TypeMapping.of(m -> m.properties(properties));
    }

    /**
     * Membangun Property dari FieldDefinition.
     */
    private Property buildProperty(FieldDefinition field) {
        co.elastic.clients.elasticsearch._types.mapping.Property.Builder builder = new Property.Builder();

        switch (field.getType()) {
            case TEXT -> {
                var textBuilder = new co.elastic.clients.elasticsearch._types.mapping.TextProperty.Builder();
                if (field.getAnalyzer() != null) {
                    textBuilder.analyzer(field.getAnalyzer());
                }
                if (field.getBoost() != 1.0) {
                    textBuilder.boost(field.getBoost());
                }
                builder.text(textBuilder.build());
            }
            case KEYWORD -> {
                var kwBuilder = new co.elastic.clients.elasticsearch._types.mapping.KeywordProperty.Builder();
                if (field.getBoost() != 1.0) {
                    kwBuilder.boost(field.getBoost());
                }
                builder.keyword(kwBuilder.build());
            }
            case INTEGER -> builder.integer(new co.elastic.clients.elasticsearch._types.mapping.IntegerNumberProperty.Builder().build());
            case LONG -> builder.long_(new co.elastic.clients.elasticsearch._types.mapping.LongNumberProperty.Builder().build());
            case DOUBLE -> builder.double_(new co.elastic.clients.elasticsearch._types.mapping.DoubleNumberProperty.Builder().build());
            case BOOLEAN -> builder.boolean_(new co.elastic.clients.elasticsearch._types.mapping.BooleanProperty.Builder().build());
            case DATE -> builder.date(new co.elastic.clients.elasticsearch._types.mapping.DateProperty.Builder().build());
            case OBJECT -> builder.object(new co.elastic.clients.elasticsearch._types.mapping.ObjectProperty.Builder().build());
        }

        return builder.build();
    }
}
