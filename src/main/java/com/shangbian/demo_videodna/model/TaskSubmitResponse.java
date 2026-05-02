package com.shangbian.demo_videodna.model;

public record TaskSubmitResponse(
        String taskId,
        String provider,
        String status
) {
}
