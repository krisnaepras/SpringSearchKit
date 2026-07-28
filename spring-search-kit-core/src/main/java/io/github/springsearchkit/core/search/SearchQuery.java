package io.github.springsearchkit.core.search;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Search query model seperti yang didefinisikan di PRD FR-06.
 *
 * <p>Field capabilities divalidasi oleh {@link io.github.springsearchkit.core.validation.SearchFieldValidator}.</p>
 */
public class SearchQuery {

    private String query;
    private List<String> searchFields;
    private Map<String, List<String>> filters;
    private Map<String, Range> ranges;
    private List<SortCriteria> sort;
    private int page;
    private int size = 20;
    private HighlightConfig highlight;
    private List<String> sourceIncludes;
    private List<String> sourceExcludes;

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public List<String> getSearchFields() { return searchFields; }
    public void setSearchFields(List<String> searchFields) { this.searchFields = searchFields; }

    public Map<String, List<String>> getFilters() { return filters; }
    public void setFilters(Map<String, List<String>> filters) { this.filters = filters; }

    public Map<String, Range> getRanges() { return ranges; }
    public void setRanges(Map<String, Range> ranges) { this.ranges = ranges; }

    public List<SortCriteria> getSort() { return sort; }
    public void setSort(List<SortCriteria> sort) { this.sort = sort; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public HighlightConfig getHighlight() { return highlight; }
    public void setHighlight(HighlightConfig highlight) { this.highlight = highlight; }

    public List<String> getSourceIncludes() { return sourceIncludes; }
    public void setSourceIncludes(List<String> sourceIncludes) { this.sourceIncludes = sourceIncludes; }
    public List<String> getSourceExcludes() { return sourceExcludes; }
    public void setSourceExcludes(List<String> sourceExcludes) { this.sourceExcludes = sourceExcludes; }

    public record Range(Object gte, Object lte, Object gt, Object lt) {}

    public record SortCriteria(String field, SortDirection direction) {
        public enum SortDirection { ASC, DESC }
    }

    public record HighlightConfig(boolean enabled, List<String> fields, String preTag, String postTag) {
        public HighlightConfig {
            if (preTag == null) preTag = "<em>";
            if (postTag == null) postTag = "</em>";
        }
        public HighlightConfig(boolean enabled, List<String> fields) {
            this(enabled, fields, "<em>", "</em>");
        }
    }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final SearchQuery instance = new SearchQuery();

        public Builder query(String query) { instance.setQuery(query); return this; }
        public Builder searchFields(List<String> fields) { instance.setSearchFields(fields); return this; }
        public Builder filter(String field, List<String> values) {
            if (instance.filters == null) instance.filters = new LinkedHashMap<>();
            instance.filters.put(field, values);
            return this;
        }
        public Builder range(String field, Object gte, Object lte) {
            if (instance.ranges == null) instance.ranges = new LinkedHashMap<>();
            instance.ranges.put(field, new Range(gte, lte, null, null));
            return this;
        }
        public Builder sort(String field, SortCriteria.SortDirection dir) {
            if (instance.sort == null) instance.sort = new java.util.ArrayList<>();
            instance.sort.add(new SortCriteria(field, dir));
            return this;
        }
        public Builder page(int page) { instance.setPage(page); return this; }
        public Builder size(int size) { instance.setSize(size); return this; }
        public Builder highlight(boolean enabled, List<String> fields) {
            instance.setHighlight(new HighlightConfig(enabled, fields));
            return this;
        }
        public SearchQuery build() { return instance; }
    }
}
