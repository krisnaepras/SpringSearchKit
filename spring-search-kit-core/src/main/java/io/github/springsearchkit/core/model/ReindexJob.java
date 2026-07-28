package io.github.springsearchkit.core.model;

import java.time.Instant;

/**
 * Reindex job untuk migrasi index tanpa downtime.
 *
 * <p>Sesuai PRD section 14: mencatat progress migrasi dari sourceIndex
 * ke targetIndex dengan validasi dan atomic alias switch.</p>
 */
public class ReindexJob {

    private String id;
    private String logicalIndex;
    private String sourceIndex;
    private String targetIndex;
    private ReindexStatus status = ReindexStatus.PENDING;
    private long total;
    private long processed;
    private long failed;
    private Instant startedAt;
    private Instant completedAt;
    private String failureReason;

    public enum ReindexStatus {
        PENDING,
        RUNNING,
        VALIDATING,
        SWITCHING,
        COMPLETED,
        FAILED
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getLogicalIndex() { return logicalIndex; }
    public void setLogicalIndex(String logicalIndex) { this.logicalIndex = logicalIndex; }

    public String getSourceIndex() { return sourceIndex; }
    public void setSourceIndex(String sourceIndex) { this.sourceIndex = sourceIndex; }

    public String getTargetIndex() { return targetIndex; }
    public void setTargetIndex(String targetIndex) { this.targetIndex = targetIndex; }

    public ReindexStatus getStatus() { return status; }
    public void setStatus(ReindexStatus status) { this.status = status; }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }

    public long getProcessed() { return processed; }
    public void setProcessed(long processed) { this.processed = processed; }

    public long getFailed() { return failed; }
    public void setFailed(long failed) { this.failed = failed; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }

    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
}
