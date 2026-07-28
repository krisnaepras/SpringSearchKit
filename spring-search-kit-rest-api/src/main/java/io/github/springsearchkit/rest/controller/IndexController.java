package io.github.springsearchkit.rest.controller;

import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.validation.IndexDefinitionValidator;
import io.github.springsearchkit.es.service.IndexManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * REST controller untuk management index lifecycle.
 *
 * <p>Endpoint management (FR-03):
 * <ul>
 *   <li>GET    /management/search-kit/indexes              — List managed indexes</li>
 *   <li>POST   /management/search-kit/indexes/{index}       — Create index</li>
 *   <li>GET    /management/search-kit/indexes/{index}/mapping — Inspect mapping</li>
 * </ul>
 */
@RestController
@RequestMapping("/management/search-kit/indexes")
public class IndexController {

    private final IndexManagementService indexManagementService;

    public IndexController(IndexManagementService indexManagementService) {
        this.indexManagementService = indexManagementService;
    }

    @GetMapping
    public List<IndexDefinition> listIndexes() {
        return indexManagementService.listManagedIndexes();
    }

    @PostMapping("/{index}")
    public ResponseEntity<String> createIndex(@PathVariable String index, @RequestBody IndexDefinition definition) {
        List<String> errors = IndexDefinitionValidator.validate(definition);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Validation failed: " + String.join("; ", errors));
        }
        try {
            String physicalName = indexManagementService.createIndex(definition);
            return ResponseEntity.status(HttpStatus.CREATED).body("Index created: " + physicalName);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create index: " + e.getMessage(), e);
        }
    }

    @GetMapping("/{index}/mapping")
    public Object getMapping(@PathVariable String index) throws IOException {
        return indexManagementService.getMapping(index);
    }
}
