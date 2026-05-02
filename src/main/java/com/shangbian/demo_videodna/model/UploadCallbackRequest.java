package com.shangbian.demo_videodna.model;

import jakarta.validation.constraints.NotBlank;

public record UploadCallbackRequest(
        @NotBlank String tenantId,
        @NotBlank String spaceId,
        @NotBlank String fileName,
        @NotBlank String fileUrl,
        long size,
        int durationSeconds
) {
}
