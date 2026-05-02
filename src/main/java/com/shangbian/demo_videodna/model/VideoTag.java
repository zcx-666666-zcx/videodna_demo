package com.shangbian.demo_videodna.model;

public record VideoTag(
        Long id,
        String tagName,
        String type,
        double confidence,
        String source
) {
}
