package io.github.springsearchkit.rest.controller;

import io.github.springsearchkit.core.search.SearchQuery;
import io.github.springsearchkit.core.search.SearchResult;
import io.github.springsearchkit.es.service.SearchService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * REST controller untuk search.
 *
 * <p>Endpoint: POST /api/v1/indexes/{index}/_search (PRD FR-06)
 */
@RestController
@RequestMapping("/api/v1/indexes/{index}")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/_search")
    public SearchResult search(@PathVariable String index, @RequestBody SearchQuery query) throws IOException {
        return searchService.search(index, query);
    }
}
