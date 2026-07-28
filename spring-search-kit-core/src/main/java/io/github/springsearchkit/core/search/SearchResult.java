package io.github.springsearchkit.core.search;

import java.util.List;
import java.util.Map;

/**
 * Search result model (PRD FR-06).
 */
public class SearchResult {

    private long tookMs;
    private long totalHits;
    private int page;
    private int size;
    private List<Hit> items;

    public long getTookMs() { return tookMs; }
    public void setTookMs(long tookMs) { this.tookMs = tookMs; }

    public long getTotalHits() { return totalHits; }
    public void setTotalHits(long totalHits) { this.totalHits = totalHits; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public List<Hit> getItems() { return items; }
    public void setItems(List<Hit> items) { this.items = items; }

    public record Hit(
            String id,
            double score,
            Map<String, Object> source,
            Map<String, List<String>> highlights
    ) {}
}
