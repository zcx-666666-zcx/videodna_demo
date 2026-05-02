package com.shangbian.demo_videodna.model;

import java.util.List;

public record VideoListItem(
        String assetId,
        String tenantId,
        String spaceId,
        String fileName,
        String fileUrl,
        int duplicateScore,
        List<VideoTag> tags
) {
}
