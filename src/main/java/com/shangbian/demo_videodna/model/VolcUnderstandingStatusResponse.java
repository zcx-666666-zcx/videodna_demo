package com.shangbian.demo_videodna.model;

public record VolcUnderstandingStatusResponse(
        String assetId,
        String taskId,
        String runId,
        String status,
        String content,
        String code,
        String message
) {
}
