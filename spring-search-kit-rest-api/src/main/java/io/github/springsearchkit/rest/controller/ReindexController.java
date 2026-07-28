package io.github.springsearchkit.rest.controller;

import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.model.ReindexJob;
import io.github.springsearchkit.core.validation.IndexDefinitionValidator;
import io.github.springsearchkit.es.service.ReindexService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * REST controller untuk reindex workflow.
 *
 * <p>Endpoint (PRD §17):
 * <ul>
 *   <li>POST   /management/search-kit/indexes/{index}/reindex    — Start reindex</li>
 *   <li>GET    /management/search-kit/reindex-jobs/{jobId}       — Get job status</li>
 *   <li>POST   /management/search-kit/reindex-jobs/{jobId}/switch — Explicit alias switch</li>
 * </ul>
 */
@RestController
@RequestMapping("/management/search-kit")
public class ReindexController {

    private final ReindexService reindexService;

    public ReindexController(ReindexService reindexService) {
        this.reindexService = reindexService;
    }

    @PostMapping("/indexes/{index}/reindex")
    public ResponseEntity<?> startReindex(
            @PathVariable String index,
            @RequestBody IndexDefinition newDefinition) throws IOException {
        var errors = IndexDefinitionValidator.validate(newDefinition);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    new ReindexError("Validation failed", errors));
        }
        var job = reindexService.startReindex(index, newDefinition);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(job);
    }

    @GetMapping("/reindex-jobs/{jobId}")
    public ReindexJob getJobStatus(@PathVariable String jobId) {
        return reindexService.getJob(jobId);
    }

    @PostMapping("/reindex-jobs/{jobId}/switch")
    public ResponseEntity<ReindexJob> switchAlias(@PathVariable String jobId) throws IOException {
        var job = reindexService.switchAlias(jobId);
        return ResponseEntity.ok(job);
    }

    @GetMapping("/reindex-jobs")
    public List<ReindexJob> listJobs() {
        return reindexService.listJobs();
    }

    record ReindexError(String message, List<String> details) {}
}
