package io.github.springsearchkit.core.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Definisi sebuah managed index.
 *
 * <p>Menyimpan konfigurasi logical index termasuk alias, versi, settings,
 * dan daftar field beserta capability-nya.</p>
 */
public class IndexDefinition {

    @NotBlank
    private String logicalName;

    @NotBlank
    private String alias;

    @Positive
    private int version = 1;

    @Positive
    private int shards = 1;

    private int replicas = 0;

    private boolean strict;

    private IndexStatus status = IndexStatus.ACTIVE;

    private Instant createdAt;

    @Valid
    private Map<String, FieldDefinition> fields = new HashMap<>();

    public IndexDefinition() {}

    public IndexDefinition(String logicalName, String alias) {
        this.logicalName = logicalName;
        this.alias = alias;
    }

    public String getLogicalName() { return logicalName; }
    public void setLogicalName(String logicalName) { this.logicalName = logicalName; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public int getShards() { return shards; }
    public void setShards(int shards) { this.shards = shards; }

    public int getReplicas() { return replicas; }
    public void setReplicas(int replicas) { this.replicas = replicas; }

    public boolean isStrict() { return strict; }
    public void setStrict(boolean strict) { this.strict = strict; }

    public IndexStatus getStatus() { return status; }
    public void setStatus(IndexStatus status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Map<String, FieldDefinition> getFields() { return fields; }
    public void setFields(Map<String, FieldDefinition> fields) { this.fields = fields; }

    /**
     * Nama fisik index dalam Elasticsearch, menggunakan pola versioned index.
     * Contoh: {@code products-v1}
     */
    public String physicalName() {
        return alias + "-v" + version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IndexDefinition that)) return false;
        return Objects.equals(logicalName, that.logicalName);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(logicalName);
    }
}
