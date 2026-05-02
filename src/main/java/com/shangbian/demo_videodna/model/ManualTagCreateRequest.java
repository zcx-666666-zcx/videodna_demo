package com.shangbian.demo_videodna.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record ManualTagCreateRequest(
        @NotBlank String tagType,
        @NotBlank String tagName,
        @DecimalMin("0.0") @DecimalMax("1.0") double confidence
) {
}
