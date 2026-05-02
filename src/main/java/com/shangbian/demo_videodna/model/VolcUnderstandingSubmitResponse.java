package com.shangbian.demo_videodna.model;

public record VolcUnderstandingSubmitResponse(
        String assetId,
        String taskId,
        String runId,
        String status,
        String provider
) {
}
