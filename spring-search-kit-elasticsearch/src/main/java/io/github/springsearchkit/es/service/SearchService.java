package io.github.springsearchkit.es.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.core.search.SourceConfig;
import co.elastic.clients.elasticsearch.core.search.SourceFilter;
import co.elastic.clients.util.NamedValue;
import io.github.springsearchkit.core.config.SearchKitProperties;
import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.search.SearchQuery;
import io.github.springsearchkit.core.search.SearchResult;
import io.github.springsearchkit.core.validation.SearchFieldValidator;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class SearchService {

    private final ElasticsearchClient client;
    private final IndexRegistry registry;
    private final int maxPageSize;

    public SearchService(ElasticsearchClient client, IndexRegistry registry, SearchKitProperties properties) {
        this.client = client;
        this.registry = registry;
        this.maxPageSize = properties.getSearch().getMaxPageSize();
    }

    public SearchResult search(String indexAlias, SearchQuery request) throws IOException {
        IndexDefinition indexDef = registry.get(indexAlias);
        if (indexDef == null) {
            throw new IllegalArgumentException("Index '" + indexAlias + "' is not managed");
        }
        List<String> errors = SearchFieldValidator.validate(request, indexDef);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Search validation: " + String.join("; ", errors));
        }
        var esRequest = buildEsRequest(indexAlias, request, indexDef);
        var esResponse = client.search(esRequest, Map.class);
        return mapResponse(esResponse, request);
    }

    private co.elastic.clients.elasticsearch.core.SearchRequest buildEsRequest(
            String indexAlias, SearchQuery request, IndexDefinition indexDef) {
        return co.elastic.clients.elasticsearch.core.SearchRequest.of(sr -> {
            sr.index(indexAlias);

            if (request.getQuery() != null && !request.getQuery().isBlank()) {
                sr.query(buildQuery(request, indexDef));
            } else {
                sr.query(Query.of(q -> q.matchAll(MatchAllQuery.of(m -> m))));
            }

            int clampedSize = Math.min(request.getSize(), maxPageSize);
            int from = Math.max(request.getPage(), 0) * clampedSize;
            sr.from(from);
            sr.size(clampedSize);

            if (request.getSort() != null && !request.getSort().isEmpty()) {
                sr.sort(request.getSort().stream()
                        .map(c -> SortOptions.of(so -> so
                                .field(f -> f.field(c.field())
                                        .order(c.direction() == SearchQuery.SortCriteria.SortDirection.ASC
                                                ? SortOrder.Asc : SortOrder.Desc))))
                        .toList());
            }

            if (request.getHighlight() != null && request.getHighlight().enabled()) {
                var hc = request.getHighlight();
                List<NamedValue<HighlightField>> fields = new ArrayList<>();
                if (hc.fields() != null) {
                    for (String f : hc.fields()) {
                        fields.add(NamedValue.of(f, HighlightField.of(h -> h
                                .preTags(hc.preTag()).postTags(hc.postTag()))));
                    }
                }
                sr.highlight(Highlight.of(h -> h.fields(fields)));
            }

            if (request.getSourceIncludes() != null || request.getSourceExcludes() != null) {
                var sf = new SourceFilter.Builder();
                if (request.getSourceIncludes() != null) sf.includes(request.getSourceIncludes());
                if (request.getSourceExcludes() != null) sf.excludes(request.getSourceExcludes());
                sr.source(SourceConfig.of(sc -> sc.filter(sf.build())));
            }
            return sr;
        });
    }

    private Query buildQuery(SearchQuery request, IndexDefinition indexDef) {
        List<Query> mustQueries = new ArrayList<>();

        if (request.getQuery() != null && !request.getQuery().isBlank()) {
            var mm = MultiMatchQuery.of(m -> {
                m.query(request.getQuery());
                if (request.getSearchFields() != null && !request.getSearchFields().isEmpty()) {
                    m.fields(request.getSearchFields().stream()
                            .map(f -> {
                                var field = indexDef.getFields().get(f);
                                double boost = field != null ? field.getBoost() : 1.0;
                                return boost != 1.0 ? f + "^" + boost : f;
                            })
                            .collect(Collectors.toList()));
                }
                return m;
            });
            mustQueries.add(Query.of(q -> q.multiMatch(mm)));
        }

        if (request.getFilters() != null) {
            for (var e : request.getFilters().entrySet()) {
                var values = e.getValue().stream().map(FieldValue::of).toList();
                mustQueries.add(Query.of(q -> q.terms(t -> t
                        .field(e.getKey())
                        .terms(TermsQueryField.of(tf -> tf.value(values))))));
            }
        }

        if (request.getRanges() != null) {
            for (var e : request.getRanges().entrySet()) {
                var range = e.getValue();
                NumberRangeQuery.Builder nr = new NumberRangeQuery.Builder();
                if (range.gte() != null) nr.gte(Double.parseDouble(range.gte().toString()));
                if (range.lte() != null) nr.lte(Double.parseDouble(range.lte().toString()));
                if (range.gt() != null) nr.gt(Double.parseDouble(range.gt().toString()));
                if (range.lt() != null) nr.lt(Double.parseDouble(range.lt().toString()));
                mustQueries.add(Query.of(q -> q.range(r -> r.number(nr.build()))));
            }
        }

        if (mustQueries.size() == 1) return mustQueries.getFirst();
        return Query.of(q -> q.bool(b -> b.must(mustQueries)));
    }

    private SearchResult mapResponse(
            co.elastic.clients.elasticsearch.core.SearchResponse<Map> es,
            SearchQuery request) {
        var r = new SearchResult();
        r.setTookMs(es.took());
        r.setTotalHits(es.hits().total() != null ? es.hits().total().value() : 0);
        r.setPage(request.getPage());
        r.setSize(request.getSize());

        List<SearchResult.Hit> hits = new ArrayList<>();
        for (var h : es.hits().hits()) {
            Map<String, List<String>> hl = new LinkedHashMap<>();
            if (h.highlight() != null) {
                for (var entry : h.highlight().entrySet()) hl.put(entry.getKey(), entry.getValue());
            }
            hits.add(new SearchResult.Hit(h.id(), h.score(), h.source(), hl));
        }
        r.setItems(hits);
        return r;
    }
}
