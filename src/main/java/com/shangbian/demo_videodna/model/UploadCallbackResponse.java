package com.shangbian.demo_videodna.model;

import java.util.List;

public record UploadCallbackResponse(
        String assetId,
        List<String> taskIds
) {
}
