package com.shangbian.demo_videodna.service;

import com.shangbian.demo_videodna.domain.AssetStatus;
import com.shangbian.demo_videodna.domain.CloudVideoAssetEntity;
import com.shangbian.demo_videodna.domain.TaskStatus;
import com.shangbian.demo_videodna.domain.TaskType;
import com.shangbian.demo_videodna.domain.VideoAiTagEntity;
import com.shangbian.demo_videodna.domain.VideoAiTaskEntity;
import com.shangbian.demo_videodna.domain.VideoDuplicateResultEntity;
import com.shangbian.demo_videodna.config.AliyunVideoAiProperties;
import com.shangbian.demo_videodna.model.AiStatusResponse;
import com.shangbian.demo_videodna.model.DnaCallbackRequest;
import com.shangbian.demo_videodna.model.ManualTagCreateRequest;
import com.shangbian.demo_videodna.model.SimilarVideoResult;
import com.shangbian.demo_videodna.model.TagCallbackRequest;
import com.shangbian.demo_videodna.model.TaskSubmitResponse;
import com.shangbian.demo_videodna.model.UploadCallbackRequest;
import com.shangbian.demo_videodna.model.UploadCallbackResponse;
import com.shangbian.demo_videodna.model.VideoListItem;
import com.shangbian.demo_videodna.model.VideoTag;
import com.shangbian.demo_videodna.model.VolcExecutionCallbackRequest;
import com.shangbian.demo_videodna.model.VolcUnderstandingStatusResponse;
import com.shangbian.demo_videodna.model.VolcUnderstandingSubmitRequest;
import com.shangbian.demo_videodna.model.VolcUnderstandingSubmitResponse;
import com.shangbian.demo_videodna.provider.VideoAiProvider;
import com.shangbian.demo_videodna.provider.VolcVideoUnderstandingProvider;
import com.shangbian.demo_videodna.repository.CloudVideoAssetRepository;
import com.shangbian.demo_videodna.repository.VideoAiTagRepository;
import com.shangbian.demo_videodna.repository.VideoAiTaskRepository;
import com.shangbian.demo_videodna.repository.VideoDuplicateResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VideoAiDemoService {
    private static final String USER_TAG_SOURCE = "user";

    private final CloudVideoAssetRepository assetRepository;
    private final VideoAiTaskRepository taskRepository;
    private final VideoDuplicateResultRepository duplicateRepository;
    private final VideoAiTagRepository tagRepository;
    private final VideoAiProvider videoAiProvider;
    private final VolcVideoUnderstandingProvider volcProvider;
    private final AliyunVideoAiProperties aliyunProperties;

    public VideoAiDemoService(CloudVideoAssetRepository assetRepository,
                              VideoAiTaskRepository taskRepository,
                              VideoDuplicateResultRepository duplicateRepository,
                              VideoAiTagRepository tagRepository,
                              VideoAiProvider videoAiProvider,
                              VolcVideoUnderstandingProvider volcProvider,
                              AliyunVideoAiProperties aliyunProperties) {
        this.assetRepository = assetRepository;
        this.taskRepository = taskRepository;
        this.duplicateRepository = duplicateRepository;
        this.tagRepository = tagRepository;
        this.videoAiProvider = videoAiProvider;
        this.volcProvider = volcProvider;
        this.aliyunProperties = aliyunProperties;
    }

    @Transactional
    public UploadCallbackResponse handleUploadCallback(UploadCallbackRequest request) {
        String assetId = "asset-" + UUID.randomUUID();
        String dnaTaskId = "dna-" + UUID.randomUUID();
        String tagTaskId = "tag-" + UUID.randomUUID();

        CloudVideoAssetEntity asset = new CloudVideoAssetEntity();
        asset.setAssetId(assetId);
        asset.setTenantId(request.tenantId());
        asset.setSpaceId(request.spaceId());
        asset.setFileName(request.fileName());
        asset.setFileUrl(request.fileUrl());
        asset.setDurationSeconds(request.durationSeconds());
        asset.setSizeBytes(request.size());
        asset.setDuplicateScore(0);
        asset.setDuplicateLevel("NONE");
        asset.setStatus(AssetStatus.PROCESSING);
        assetRepository.save(asset);

        VideoAiTaskEntity dnaTask = createTask(assetId, dnaTaskId, TaskType.DNA);
        VideoAiTaskEntity tagTask = createTask(assetId, tagTaskId, TaskType.TAG);
        submitSingleJob(assetId, request, dnaTask, true);
        submitSingleJob(assetId, request, tagTask, false);

        return new UploadCallbackResponse(assetId, List.of(dnaTaskId, tagTaskId));
    }

    @Transactional
    public TaskSubmitResponse handleDnaCallback(String assetId, DnaCallbackRequest request, String callbackToken) {
        verifyCallbackToken(callbackToken);
        CloudVideoAssetEntity asset = requireAsset(assetId);
        VideoAiTaskEntity dnaTask = requireTask(assetId, request.taskId(), TaskType.DNA);
        dnaTask.setProvider(request.provider());
        dnaTask.setStatus(TaskStatus.SUCCEEDED);
        dnaTask.setCallbackPayload(toJson(request));
        taskRepository.save(dnaTask);

        duplicateRepository.deleteByAssetId(assetId);
        int maxScore = 0;
        for (DnaCallbackRequest.MatchItem match : request.matches()) {
            VideoDuplicateResultEntity duplicate = new VideoDuplicateResultEntity();
            duplicate.setAssetId(assetId);
            duplicate.setMatchedAssetId(match.matchedAssetId());
            duplicate.setScore(match.score());
            duplicate.setStartTimeSeconds(match.startTime());
            duplicate.setEndTimeSeconds(match.endTime());
            duplicate.setProvider(request.provider());
            duplicateRepository.save(duplicate);
            if (match.score() > maxScore) {
                maxScore = match.score();
            }
        }
        asset.setDuplicateScore(maxScore);
        asset.setDuplicateLevel(calculateLevel(maxScore));
        updateAssetStatus(asset);
        assetRepository.save(asset);

        return new TaskSubmitResponse(dnaTask.getTaskId(), dnaTask.getProvider(), dnaTask.getStatus().name());
    }

    @Transactional
    public TaskSubmitResponse handleTagCallback(String assetId, TagCallbackRequest request, String callbackToken) {
        verifyCallbackToken(callbackToken);
        requireAsset(assetId);
        VideoAiTaskEntity tagTask = requireTask(assetId, request.taskId(), TaskType.TAG);
        tagTask.setProvider(request.source());
        tagTask.setStatus(TaskStatus.SUCCEEDED);
        tagTask.setCallbackPayload(toJson(request));
        taskRepository.save(tagTask);

        tagRepository.deleteByAssetId(assetId);
        for (TagCallbackRequest.TagItem item : request.tags()) {
            VideoAiTagEntity tag = new VideoAiTagEntity();
            tag.setAssetId(assetId);
            tag.setTagType(item.tagType());
            tag.setTagName(item.tagName());
            tag.setConfidence(BigDecimal.valueOf(item.confidence()));
            tag.setSource(request.source());
            tagRepository.save(tag);
        }

        CloudVideoAssetEntity asset = requireAsset(assetId);
        updateAssetStatus(asset);
        assetRepository.save(asset);
        return new TaskSubmitResponse(tagTask.getTaskId(), tagTask.getProvider(), tagTask.getStatus().name());
    }

    public AiStatusResponse getAiStatus(String assetId) {
        requireAsset(assetId);
        String dnaStatus = taskRepository.findByAssetIdAndTaskType(assetId, TaskType.DNA)
                .map(task -> task.getStatus().name())
                .orElse(TaskStatus.PENDING.name());
        String tagStatus = taskRepository.findByAssetIdAndTaskType(assetId, TaskType.TAG)
                .map(task -> task.getStatus().name())
                .orElse(TaskStatus.PENDING.name());
        return new AiStatusResponse(assetId, dnaStatus, tagStatus);
    }

    @Transactional
    public AiStatusResponse refreshAiStatus(String assetId) {
        CloudVideoAssetEntity asset = requireAsset(assetId);
        List<VideoAiTaskEntity> tasks = taskRepository.findByAssetId(assetId);
        for (VideoAiTaskEntity task : tasks) {
            if (task.getStatus() != TaskStatus.PROCESSING || task.getProviderJobId() == null) {
                continue;
            }
            // Fallback for DNA jobs whose submit response did not include a parseable JobId.
            if (task.getTaskType() == TaskType.DNA && task.getProviderJobId().startsWith("unknown-job-")) {
                boolean hasDnaResult = applyDnaResult(asset, task.getProviderJobId());
                if (hasDnaResult) {
                    task.setStatus(TaskStatus.SUCCEEDED);
                    taskRepository.save(task);
                    continue;
                }
            }
            videoAiProvider.queryJobStatus(task.getProviderJobId()).ifPresent(job -> {
                TaskStatus latest = mapProviderStatus(job.status());
                if (latest == TaskStatus.PROCESSING) {
                    return;
                }
                task.setStatus(latest);
                if (latest == TaskStatus.FAILED) {
                    task.setFailReason("aliyun job failed: " + job.code() + " - " + job.message());
                }
                if (latest == TaskStatus.SUCCEEDED && task.getTaskType() == TaskType.DNA) {
                    applyDnaResult(asset, task.getProviderJobId());
                }
            });
            taskRepository.save(task);
        }
        updateAssetStatus(asset);
        assetRepository.save(asset);
        return getAiStatus(assetId);
    }

    public List<SimilarVideoResult> getSimilarResults(String assetId) {
        requireAsset(assetId);
        return duplicateRepository.findByAssetIdOrderByScoreDesc(assetId).stream()
                .map(item -> new SimilarVideoResult(
                        item.getMatchedAssetId(),
                        item.getScore(),
                        item.getStartTimeSeconds(),
                        item.getEndTimeSeconds()
                ))
                .limit(5)
                .collect(Collectors.toList());
    }

    public List<VideoTag> getTags(String assetId, String source) {
        requireAsset(assetId);
        return filterTagsBySource(assetId, source).stream()
                .map(this::toVideoTag)
                .collect(Collectors.toList());
    }

    @Transactional
    public VideoTag addManualTag(String assetId, ManualTagCreateRequest request) {
        requireAsset(assetId);
        VideoAiTagEntity tag = new VideoAiTagEntity();
        tag.setAssetId(assetId);
        tag.setTagType(request.tagType());
        tag.setTagName(request.tagName());
        tag.setConfidence(BigDecimal.valueOf(request.confidence()));
        tag.setSource(USER_TAG_SOURCE);
        VideoAiTagEntity saved = tagRepository.save(tag);
        return toVideoTag(saved);
    }

    @Transactional
    public void deleteManualTag(String assetId, Long tagId) {
        requireAsset(assetId);
        VideoAiTagEntity tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new IllegalArgumentException("tag not found: " + tagId));
        if (!tag.getAssetId().equals(assetId)) {
            throw new IllegalArgumentException("tag does not belong to asset: " + tagId);
        }
        if (!isUserTag(tag.getSource())) {
            throw new IllegalArgumentException("only manual tag can be deleted: " + tagId);
        }
        tagRepository.delete(tag);
    }

    public List<VideoListItem> listVideos(String sort) {
        Comparator<CloudVideoAssetEntity> sortBy = "similarity".equalsIgnoreCase(sort)
                ? Comparator.comparingInt(CloudVideoAssetEntity::getDuplicateScore).reversed()
                : Comparator.comparing(CloudVideoAssetEntity::getCreatedAt).reversed();

        return assetRepository.findAll().stream()
                .sorted(sortBy)
                .map(item -> new VideoListItem(
                        item.getAssetId(),
                        item.getTenantId(),
                        item.getSpaceId(),
                        item.getFileName(),
                        item.getFileUrl(),
                        item.getDuplicateScore(),
                        tagRepository.findByAssetId(item.getAssetId()).stream()
                                .map(this::toVideoTag)
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public VolcUnderstandingSubmitResponse submitVolcUnderstanding(VolcUnderstandingSubmitRequest request) {
        String assetId = "asset-" + UUID.randomUUID();
        String taskId = "understanding-" + UUID.randomUUID();
        CloudVideoAssetEntity asset = new CloudVideoAssetEntity();
        asset.setAssetId(assetId);
        asset.setTenantId(request.tenantId());
        asset.setSpaceId(request.spaceId());
        asset.setFileName(request.fileName());
        asset.setFileUrl(request.ossSignedUrl());
        asset.setDurationSeconds(0);
        asset.setSizeBytes(0L);
        asset.setDuplicateScore(0);
        asset.setDuplicateLevel("NONE");
        asset.setStatus(AssetStatus.PROCESSING);
        assetRepository.save(asset);

        VideoAiTaskEntity task = createTask(assetId, taskId, TaskType.UNDERSTANDING);
        try {
            String runId = volcProvider.submitUnderstandingJob(
                    request.ossSignedUrl(),
                    request.fileName(),
                    request.prompt(),
                    request.callbackArgs()
            );
            task.setProvider(volcProvider.providerName());
            task.setProviderJobId(runId);
            task.setStatus(TaskStatus.PROCESSING);
            taskRepository.save(task);
            return new VolcUnderstandingSubmitResponse(assetId, taskId, runId, task.getStatus().name(), task.getProvider());
        } catch (Exception ex) {
            task.setStatus(TaskStatus.FAILED);
            task.setFailReason(ex.getMessage());
            taskRepository.save(task);
            asset.setStatus(AssetStatus.FAILED);
            assetRepository.save(asset);
            throw ex;
        }
    }

    @Transactional
    public VolcUnderstandingStatusResponse queryVolcUnderstandingStatus(String assetId, String taskId) {
        requireAsset(assetId);
        VideoAiTaskEntity task = requireTask(assetId, taskId, TaskType.UNDERSTANDING);
        if (task.getProviderJobId() == null) {
            throw new IllegalArgumentException("run id not found for task: " + taskId);
        }
        VolcVideoUnderstandingProvider.ExecutionQueryResult result = volcProvider.queryExecution(task.getProviderJobId());
        TaskStatus latest = mapProviderStatus(result.status());
        if (latest != TaskStatus.PROCESSING) {
            task.setStatus(latest);
            task.setCallbackPayload(result.content());
            if (latest == TaskStatus.FAILED) {
                task.setFailReason(result.code() + " - " + result.message());
                requireAsset(assetId).setStatus(AssetStatus.FAILED);
            } else {
                requireAsset(assetId).setStatus(AssetStatus.READY);
            }
            taskRepository.save(task);
            assetRepository.save(requireAsset(assetId));
        }
        return new VolcUnderstandingStatusResponse(
                assetId,
                taskId,
                task.getProviderJobId(),
                task.getStatus().name(),
                result.content(),
                result.code(),
                result.message()
        );
    }

    @Transactional
    public void handleVolcExecutionCallback(String callbackToken, VolcExecutionCallbackRequest request) {
        verifyCallbackToken(callbackToken);
        if (!"ExecutionComplete".equalsIgnoreCase(request.eventType())) {
            return;
        }
        String runId = request.data().runId();
        VideoAiTaskEntity task = taskRepository.findByProviderJobId(runId)
                .orElseThrow(() -> new IllegalArgumentException("task not found for runId: " + runId));
        if (task.getTaskType() != TaskType.UNDERSTANDING) {
            return;
        }
        TaskStatus latest = mapProviderStatus(request.data().status());
        task.setStatus(latest);
        String content = extractVolcContent(request);
        task.setCallbackPayload(content);
        if (latest == TaskStatus.FAILED) {
            task.setFailReason(request.data().code());
        }
        taskRepository.save(task);

        CloudVideoAssetEntity asset = requireAsset(task.getAssetId());
        asset.setStatus(latest == TaskStatus.SUCCEEDED ? AssetStatus.READY : AssetStatus.FAILED);
        assetRepository.save(asset);
    }

    private VideoAiTaskEntity createTask(String assetId, String taskId, TaskType type) {
        VideoAiTaskEntity task = new VideoAiTaskEntity();
        task.setTaskId(taskId);
        task.setAssetId(assetId);
        task.setTaskType(type);
        task.setProvider(videoAiProvider.providerName());
        task.setStatus(TaskStatus.PENDING);
        return taskRepository.save(task);
    }

    private void submitSingleJob(String assetId,
                                 UploadCallbackRequest request,
                                 VideoAiTaskEntity task,
                                 boolean dna) {
        try {
            String providerJobId = dna
                    ? videoAiProvider.submitDnaJob(assetId, request, task.getTaskId())
                    : videoAiProvider.submitTagJob(assetId, request, task.getTaskId());
            task.setProviderJobId(providerJobId);
            task.setStatus(TaskStatus.PROCESSING);
        } catch (Exception ex) {
            task.setStatus(TaskStatus.FAILED);
            task.setFailReason(ex.getMessage());
        }
        taskRepository.save(task);
    }

    private CloudVideoAssetEntity requireAsset(String assetId) {
        return assetRepository.findByAssetId(assetId)
                .orElseThrow(() -> new IllegalArgumentException("asset not found: " + assetId));
    }

    private VideoAiTaskEntity requireTask(String assetId, String taskId, TaskType expectedType) {
        VideoAiTaskEntity task = taskRepository.findByTaskId(taskId)
                .orElseThrow(() -> new IllegalArgumentException("task not found: " + taskId));
        if (!task.getAssetId().equals(assetId) || task.getTaskType() != expectedType) {
            throw new IllegalArgumentException("task does not belong to asset/type: " + taskId);
        }
        return task;
    }

    private String extractVolcContent(VolcExecutionCallbackRequest request) {
        if (request.data().output() == null || request.data().output().task() == null) {
            return "";
        }
        VolcExecutionCallbackRequest.TaskOutput taskOutput = request.data().output().task();
        if (taskOutput.vision() != null && taskOutput.vision().content() != null) {
            return taskOutput.vision().content();
        }
        if (taskOutput.videoUnderstanding() != null && taskOutput.videoUnderstanding().content() != null) {
            return taskOutput.videoUnderstanding().content();
        }
        return "";
    }

    private void updateAssetStatus(CloudVideoAssetEntity asset) {
        TaskStatus dna = taskRepository.findByAssetIdAndTaskType(asset.getAssetId(), TaskType.DNA)
                .map(VideoAiTaskEntity::getStatus).orElse(TaskStatus.PENDING);
        TaskStatus tag = taskRepository.findByAssetIdAndTaskType(asset.getAssetId(), TaskType.TAG)
                .map(VideoAiTaskEntity::getStatus).orElse(TaskStatus.PENDING);
        if (dna == TaskStatus.SUCCEEDED && tag == TaskStatus.SUCCEEDED) {
            asset.setStatus(AssetStatus.READY);
        } else if (dna == TaskStatus.FAILED && tag == TaskStatus.FAILED) {
            asset.setStatus(AssetStatus.FAILED);
        } else if (dna == TaskStatus.FAILED || tag == TaskStatus.FAILED) {
            asset.setStatus(AssetStatus.PARTIAL_FAILED);
        } else {
            asset.setStatus(AssetStatus.PROCESSING);
        }
    }

    private boolean applyDnaResult(CloudVideoAssetEntity asset, String providerJobId) {
        List<VideoAiProvider.DnaMatchResult> matches = videoAiProvider.queryDnaResult(providerJobId, asset.getFileUrl());
        if (matches.isEmpty()) {
            return false;
        }
        duplicateRepository.deleteByAssetId(asset.getAssetId());
        int maxScore = 0;
        for (VideoAiProvider.DnaMatchResult match : matches) {
            VideoDuplicateResultEntity duplicate = new VideoDuplicateResultEntity();
            duplicate.setAssetId(asset.getAssetId());
            duplicate.setMatchedAssetId(match.matchedAssetId());
            duplicate.setScore(match.score());
            duplicate.setStartTimeSeconds(match.startTime());
            duplicate.setEndTimeSeconds(match.endTime());
            duplicate.setProvider(videoAiProvider.providerName());
            duplicateRepository.save(duplicate);
            maxScore = Math.max(maxScore, match.score());
        }
        asset.setDuplicateScore(maxScore);
        asset.setDuplicateLevel(calculateLevel(maxScore));
        return true;
    }

    private TaskStatus mapProviderStatus(String status) {
        if (status == null) {
            return TaskStatus.PROCESSING;
        }
        if ("success".equalsIgnoreCase(status)) {
            return TaskStatus.SUCCEEDED;
        }
        if ("Success".equalsIgnoreCase(status)) {
            return TaskStatus.SUCCEEDED;
        }
        if ("fail".equalsIgnoreCase(status)) {
            return TaskStatus.FAILED;
        }
        if ("Fail".equalsIgnoreCase(status)) {
            return TaskStatus.FAILED;
        }
        if ("Queuing".equalsIgnoreCase(status) || "Analysing".equalsIgnoreCase(status)) {
            return TaskStatus.PROCESSING;
        }
        return TaskStatus.PROCESSING;
    }

    private String calculateLevel(int score) {
        if (score >= 90) {
            return "HIGH";
        }
        if (score >= 70) {
            return "MEDIUM";
        }
        return "LOW";
    }

    private String toJson(Object value) {
        return String.valueOf(value);
    }

    private List<VideoAiTagEntity> filterTagsBySource(String assetId, String source) {
        String normalized = source == null ? "all" : source.trim().toLowerCase(Locale.ROOT);
        if ("all".equals(normalized)) {
            return tagRepository.findByAssetId(assetId);
        }
        if ("user".equals(normalized)) {
            return tagRepository.findByAssetIdAndSourceIgnoreCase(assetId, USER_TAG_SOURCE);
        }
        if ("ai".equals(normalized)) {
            return tagRepository.findByAssetId(assetId).stream()
                    .filter(tag -> !isUserTag(tag.getSource()))
                    .collect(Collectors.toList());
        }
        throw new IllegalArgumentException("invalid source: " + source + ", allowed: all|ai|user");
    }

    private boolean isUserTag(String source) {
        return source != null && USER_TAG_SOURCE.equalsIgnoreCase(source);
    }

    private VideoTag toVideoTag(VideoAiTagEntity tag) {
        return new VideoTag(
                tag.getId(),
                tag.getTagName(),
                tag.getTagType(),
                tag.getConfidence().doubleValue(),
                tag.getSource()
        );
    }

    private void verifyCallbackToken(String callbackToken) {
        if (!aliyunProperties.getCallbackToken().equals(callbackToken)) {
            throw new SecurityException("invalid callback token");
        }
    }
}
