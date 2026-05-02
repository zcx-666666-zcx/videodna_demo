package com.shangbian.demo_videodna.provider;

import com.shangbian.demo_videodna.domain.TaskType;
import com.shangbian.demo_videodna.model.UploadCallbackRequest;

import java.util.List;
import java.util.Optional;

public interface VideoAiProvider {

    String providerName();

    String submitDnaJob(String assetId, UploadCallbackRequest request, String taskId);

    String submitTagJob(String assetId, UploadCallbackRequest request, String taskId);

    Optional<JobStatusResult> queryJobStatus(String providerJobId);

    List<DnaMatchResult> queryDnaResult(String providerJobId, String fileRef);

    record JobStatusResult(TaskType taskType, String status, String code, String message) {}

    record DnaMatchResult(String matchedAssetId, int score, int startTime, int endTime) {}
}
