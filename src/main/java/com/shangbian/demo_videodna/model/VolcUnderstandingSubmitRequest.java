package com.shangbian.demo_videodna.model;

import jakarta.validation.constraints.NotBlank;

public record VolcUnderstandingSubmitRequest(
        @NotBlank String tenantId,
        @NotBlank String spaceId,
        @NotBlank String fileName,
        @NotBlank String ossSignedUrl,
        String prompt,
        String callbackArgs
) {
}
