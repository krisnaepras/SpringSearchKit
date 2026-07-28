package io.github.springsearchkit.rest.controller;

import io.github.springsearchkit.es.service.BulkIndexingService;
import io.github.springsearchkit.es.service.DocumentService;
import io.github.springsearchkit.rest.dto.BulkResponseDto;
import io.github.springsearchkit.rest.dto.DocumentResponse;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST controller untuk CRUD dokumen dan bulk indexing.
 *
 * <p>Endpoint (PRD §17):
 * <ul>
 *   <li>PUT    /api/v1/indexes/{index}/documents/{id}        — Create or replace document</li>
 *   <li>GET    /api/v1/indexes/{index}/documents/{id}        — Get document</li>
 *   <li>DELETE /api/v1/indexes/{index}/documents/{id}        — Delete document</li>
 *   <li>POST   /api/v1/indexes/{index}/documents/_bulk       — Bulk index</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/indexes/{index}/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final BulkIndexingService bulkIndexingService;

    public DocumentController(DocumentService documentService, BulkIndexingService bulkIndexingService) {
        this.documentService = documentService;
        this.bulkIndexingService = bulkIndexingService;
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentResponse> indexDocument(
            @PathVariable String index,
            @PathVariable @NotBlank String id,
            @RequestBody Map<String, Object> source) throws IOException {
        if (id.isBlank()) {
            throw new IllegalArgumentException("Document ID must not be empty");
        }
        var response = documentService.indexDocument(index, id, source);
        return ResponseEntity.ok(new DocumentResponse(
                response.index(), response.id(), response.result().jsonValue(),
                response.version(), true
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getDocument(
            @PathVariable String index,
            @PathVariable String id) throws IOException {
        var response = documentService.getDocument(index, id);
        if (!response.found()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new DocumentResponse(index, id, null, 0, false));
        }
        return ResponseEntity.ok(new DocumentResponse(
                index, response.id(), "get",
                response.version(), true
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable String index,
            @PathVariable String id) throws IOException {
        documentService.deleteDocument(index, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/_bulk")
    public ResponseEntity<BulkResponseDto> bulkIndex(
            @PathVariable String index,
            @RequestBody List<Map<String, Object>> documents) throws IOException {
        if (documents == null || documents.isEmpty()) {
            throw new IllegalArgumentException("Bulk request must contain at least one document");
        }
        List<BulkIndexingService.BulkDocument> bulkDocs = documents.stream()
                .map(doc -> {
                    String id = doc.containsKey("id") ? String.valueOf(doc.get("id")) : null;
                    if (id == null) throw new IllegalArgumentException("Each document must have an 'id' field");
                    @SuppressWarnings("unchecked")
                    Map<String, Object> source = doc.containsKey("source")
                            ? (Map<String, Object>) doc.get("source")
                            : doc;
                    return new BulkIndexingService.BulkDocument(id, source);
                })
                .toList();

        var result = bulkIndexingService.bulkIndex(index, bulkDocs);
        return ResponseEntity.ok(new BulkResponseDto(
                result.tookMs(), result.errors(),
                result.successCount(), result.failedCount(),
                result.items().stream()
                        .map(item -> new BulkResponseDto.ItemResult(
                                item.index(), item.id(), item.success(), item.errorMessage()))
                        .toList()
        ));
    }
}
