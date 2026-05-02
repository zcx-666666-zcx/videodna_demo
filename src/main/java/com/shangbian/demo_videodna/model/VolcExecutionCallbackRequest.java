package com.shangbian.demo_videodna.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VolcExecutionCallbackRequest(
        @NotBlank String eventType,
        @NotNull CallbackData data
) {
    public record CallbackData(
            @NotBlank String runId,
            @NotBlank String status,
            String code,
            Operation operation,
            Output output
    ) {}

    public record Operation(
            @NotBlank String type,
            @NotNull Task task
    ) {}

    public record Task(
            @NotBlank String type
    ) {}

    public record Output(
            @NotBlank String type,
            @NotNull TaskOutput task
    ) {}

    public record TaskOutput(
            @NotBlank String type,
            VisionOutput vision,
            @JsonProperty("VideoUnderstanding")
            VideoUnderstandingOutput videoUnderstanding
    ) {}

    public record VisionOutput(String content) {}

    public record VideoUnderstandingOutput(String content) {}
}
