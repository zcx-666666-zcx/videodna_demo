package com.shangbian.demo_videodna.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record DnaCallbackRequest(
        @NotBlank String taskId,
        @NotBlank String provider,
        @NotEmpty @Valid List<MatchItem> matches
) {
    public record MatchItem(
            @NotBlank String matchedAssetId,
            @Min(0) @Max(100) int score,
            @Min(0) int startTime,
            @Min(0) int endTime
    ) {
    }
}
