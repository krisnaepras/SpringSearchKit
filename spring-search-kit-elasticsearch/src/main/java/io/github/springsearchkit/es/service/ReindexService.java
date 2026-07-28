package io.github.springsearchkit.es.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Conflicts;
import co.elastic.clients.elasticsearch.core.ReindexRequest;
import co.elastic.clients.elasticsearch.core.ReindexResponse;
import co.elastic.clients.elasticsearch.indices.update_aliases.Action;
import io.github.springsearchkit.core.model.IndexDefinition;
import io.github.springsearchkit.core.model.IndexStatus;
import io.github.springsearchkit.core.model.ReindexJob;
import io.github.springsearchkit.core.model.ReindexJob.ReindexStatus;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service untuk reindex workflow (PRD §15).
 *
 * <p>Langkah:</p>
 * <ol>
 *   <li>Validasi definisi index baru</li>
 *   <li>Buat physical index baru</li>
 *   <li>Copy dokumen dari current index</li>
 *   <li>Validasi document count</li>
 *   <li>Atomic switch alias</li>
 *   <li>Mark previous index sebagai retired</li>
 * </ol>
 */
public class ReindexService {

    private final ElasticsearchClient client;
    private final IndexManagementService indexManagement;
    private final IndexRegistry registry;
    private final ConcurrentHashMap<String, ReindexJob> jobs = new ConcurrentHashMap<>();

    public ReindexService(
            ElasticsearchClient client,
            IndexManagementService indexManagement,
            IndexRegistry registry) {
        this.client = client;
        this.indexManagement = indexManagement;
        this.registry = registry;
    }

    /**
     * Memulai reindex untuk logical index dengan definisi baru.
     */
    public ReindexJob startReindex(String logicalIndex, IndexDefinition newDefinition) throws IOException {
        IndexDefinition currentDef = registry.get(logicalIndex);
        if (currentDef == null) {
            throw new IllegalArgumentException("Index '" + logicalIndex + "' is not managed");
        }

        String jobId = UUID.randomUUID().toString();
        String sourceIndex = currentDef.physicalName();
        String targetIndex = logicalIndex + "-v" + newDefinition.getVersion();

        ReindexJob job = new ReindexJob();
        job.setId(jobId);
        job.setLogicalIndex(logicalIndex);
        job.setSourceIndex(sourceIndex);
        job.setTargetIndex(targetIndex);
        job.setStatus(ReindexStatus.PENDING);
        job.setStartedAt(Instant.now());
        jobs.put(jobId, job);

        // Langkah 1: Validasi ada di controller
        // Langkah 2: Buat index baru
        job.setStatus(ReindexStatus.RUNNING);
        try {
            indexManagement.createIndex(newDefinition);
        } catch (Exception e) {
            job.setStatus(ReindexStatus.FAILED);
            job.setFailureReason("Failed to create target index: " + e.getMessage());
            job.setCompletedAt(Instant.now());
            return job;
        }

        // Langkah 3: Copy dokumen via ES reindex API
        try {
            ReindexResponse response = client.reindex(ReindexRequest.of(r -> r
                    .source(s -> s.index(sourceIndex))
                    .dest(d -> d.index(targetIndex))
                    .conflicts(Conflicts.Proceed)
                    .refresh(true)
            ));
            job.setTotal(response.total());
            job.setProcessed(response.created() + response.updated());
            job.setFailed(response.failures() != null ? response.failures().size() : 0);
        } catch (Exception e) {
            job.setStatus(ReindexStatus.FAILED);
            job.setFailureReason("Reindex failed: " + e.getMessage());
            job.setCompletedAt(Instant.now());
            return job;
        }

        // Langkah 4-5: Selesai, tunggu switch
        job.setStatus(ReindexStatus.VALIDATING);
        return job;
    }

    /**
     * Atomic alias switch. (PRD §15 langkah 6-7)
     * Memindahkan alias dari source index ke target index.
     */
    public ReindexJob switchAlias(String jobId) throws IOException {
        ReindexJob job = jobs.get(jobId);
        if (job == null) throw new IllegalArgumentException("Job not found: " + jobId);
        if (job.getStatus() != ReindexStatus.VALIDATING) {
            throw new IllegalStateException("Job '" + jobId + "' is not in VALIDATING state");
        }

        job.setStatus(ReindexStatus.SWITCHING);

        try {
            // Atomic: remove alias from old, add to new
            client.indices().updateAliases(a -> a.actions(
                    Action.of(x -> x.remove(r -> r.index(job.getSourceIndex()).alias(job.getLogicalIndex()))),
                    Action.of(x -> x.add(r -> r.index(job.getTargetIndex()).alias(job.getLogicalIndex())))
            ));

            job.setStatus(ReindexStatus.COMPLETED);
            job.setCompletedAt(Instant.now());

            // Update registry
            IndexDefinition def = registry.get(job.getLogicalIndex());
            if (def != null) {
                def.setVersion(def.getVersion() + 1);
                def.setStatus(IndexStatus.ACTIVE);
            }

        } catch (Exception e) {
            job.setStatus(ReindexStatus.FAILED);
            job.setFailureReason("Alias switch failed: " + e.getMessage());
            job.setCompletedAt(Instant.now());
        }

        return job;
    }

    /**
     * Mendapatkan status reindex job.
     */
    public ReindexJob getJob(String jobId) {
        ReindexJob job = jobs.get(jobId);
        if (job == null) throw new IllegalArgumentException("Job not found: " + jobId);
        return job;
    }

    /**
     * Semua reindex jobs.
     */
    public List<ReindexJob> listJobs() {
        return new ArrayList<>(jobs.values());
    }
}
