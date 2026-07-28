package io.github.springsearchkit.rest.dto;

import java.util.List;

public record BulkResponseDto(
        long tookMs,
        boolean errors,
        long successCount,
        long failedCount,
        List<ItemResult> items
) {
    public record ItemResult(String index, String id, boolean success, String errorMessage) {}
}
