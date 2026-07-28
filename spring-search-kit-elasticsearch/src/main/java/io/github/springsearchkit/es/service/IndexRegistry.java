package io.github.springsearchkit.es.service;

import io.github.springsearchkit.core.model.IndexDefinition;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry untuk managed index yang sedang aktif.
 *
 * <p>Menyimpan state {@link IndexDefinition} dari index yang sudah dibuat
 * dan dikelola oleh SpringSearchKit.</p>
 */
public class IndexRegistry {

    private final ConcurrentHashMap<String, IndexDefinition> indexes = new ConcurrentHashMap<>();

    /**
     * Mendaftarkan index yang sudah dibuat.
     */
    public void register(IndexDefinition definition) {
        indexes.put(definition.getLogicalName(), definition);
    }

    /**
     * Mendapatkan definisi index berdasarkan logical name.
     */
    public IndexDefinition get(String logicalName) {
        return indexes.get(logicalName);
    }

    /**
     * Menghapus index dari registry (setelah dihapus dari ES).
     */
    public IndexDefinition remove(String logicalName) {
        return indexes.remove(logicalName);
    }

    /**
     * Semua index yang terdaftar.
     */
    public Collection<IndexDefinition> list() {
        return indexes.values();
    }

    /**
     * Cek apakah index sudah terdaftar.
     */
    public boolean contains(String logicalName) {
        return indexes.containsKey(logicalName);
    }

    /**
     * Jumlah index terdaftar.
     */
    public int size() {
        return indexes.size();
    }
}
