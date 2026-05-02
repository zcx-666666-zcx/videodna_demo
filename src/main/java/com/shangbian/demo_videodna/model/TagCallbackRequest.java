package com.shangbian.demo_videodna.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record TagCallbackRequest(
        @NotBlank String taskId,
        @NotBlank String source,
        @NotEmpty @Valid List<TagItem> tags
) {
    public record TagItem(
            @NotBlank String tagType,
            @NotBlank String tagName,
            @DecimalMin("0.0") @DecimalMax("1.0") double confidence
    ) {
    }
}
