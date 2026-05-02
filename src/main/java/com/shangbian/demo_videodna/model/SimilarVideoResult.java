package com.shangbian.demo_videodna.model;

public record SimilarVideoResult(
        String matchedAssetId,
        int score,
        int startTime,
        int endTime
) {
}
