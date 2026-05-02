package com.shangbian.demo_videodna.provider;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.shangbian.demo_videodna.config.AliyunVideoAiProperties;
import com.shangbian.demo_videodna.domain.TaskType;
import com.shangbian.demo_videodna.model.UploadCallbackRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class AliyunVideoAiProvider implements VideoAiProvider {

    private final AliyunVideoAiProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AliyunVideoAiProvider(AliyunVideoAiProperties properties) {
        this.properties = properties;
    }

    @Override
    public String providerName() {
        return properties.getProviderName();
    }

    @Override
    public String submitDnaJob(String assetId, UploadCallbackRequest request, String taskId) {
        return submitRpc(taskId, properties.getDna(), assetId, request.fileUrl(), "DNA");
    }

    @Override
    public String submitTagJob(String assetId, UploadCallbackRequest request, String taskId) {
        return submitRpc(taskId, properties.getTag(), assetId, request.fileUrl(), "TAG");
    }

    private String submitRpc(String taskId,
                             AliyunVideoAiProperties.RpcConfig rpc,
                             String assetId,
                             String fileUrl,
                             String type) {
        if (!properties.isEnabled()) {
            return "mock-job-" + UUID.randomUUID();
        }
        validateRpcConfig(rpc, type);
        IClientProfile profile = DefaultProfile.getProfile(
                properties.getRegionId(),
                properties.getAccessKeyId(),
                properties.getAccessKeySecret()
        );
        IAcsClient client = new DefaultAcsClient(profile);
        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain(rpc.getDomain());
        request.setSysVersion(rpc.getVersion());
        request.setSysAction(rpc.getAction());
        if ("SubmitFpShotJob".equalsIgnoreCase(rpc.getAction())) {
            submitMpsDnaJobRequest(request, rpc, fileUrl);
        } else if ("SubmitAIJob".equalsIgnoreCase(rpc.getAction())) {
            submitVodAiJobRequest(request, rpc, taskId, assetId, fileUrl);
        } else {
            request.putQueryParameter("TaskId", taskId);
            request.putQueryParameter("AssetId", assetId);
            request.putQueryParameter("InputUrl", fileUrl);
            request.putQueryParameter("CallbackToken", properties.getCallbackToken());
        }
        try {
            CommonResponse response = client.getCommonResponse(request);
            return parseJobId(response.getData());
        } catch (ClientException e) {
            throw new IllegalStateException("failed to submit " + type + " job to aliyun: " + e.getErrMsg(), e);
        }
    }

    @Override
    public Optional<JobStatusResult> queryJobStatus(String providerJobId) {
        if (!properties.isEnabled() || isBlank(providerJobId) || providerJobId.startsWith("unknown-job-")) {
            return Optional.empty();
        }
        AliyunVideoAiProperties.RpcConfig dna = properties.getDna();
        if ("SubmitFpShotJob".equalsIgnoreCase(dna.getAction())) {
            return queryMpsDnaJobStatus(providerJobId, dna);
        }
        CommonRequest request = createBaseRequest("vod.aliyuncs.com", "2017-03-21", "ListAIJob");
        request.putQueryParameter("JobIds", providerJobId);
        try {
            CommonResponse response = createClient().getCommonResponse(request);
            JsonNode root = objectMapper.readTree(response.getData());
            JsonNode aiJob = root.path("AIJobList").path("AIJob");
            if (!aiJob.isArray() || aiJob.isEmpty()) {
                return Optional.empty();
            }
            JsonNode first = aiJob.get(0);
            return Optional.of(new JobStatusResult(
                    mapTaskType(first.path("Type").asText()),
                    first.path("Status").asText(),
                    first.path("Code").asText(),
                    first.path("Message").asText()
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public List<DnaMatchResult> queryDnaResult(String providerJobId, String fileRef) {
        if (!properties.isEnabled()) {
            return List.of();
        }
        AliyunVideoAiProperties.RpcConfig dna = properties.getDna();
        if ("SubmitFpShotJob".equalsIgnoreCase(dna.getAction())) {
            return queryMpsDnaResult(providerJobId, dna);
        }
        String mediaId = parseMediaId(fileRef);
        if (isBlank(mediaId)) {
            return List.of();
        }
        CommonRequest request = createBaseRequest("vod.aliyuncs.com", "2017-03-21", "GetMediaDNAResult");
        request.putQueryParameter("MediaId", mediaId);
        try {
            CommonResponse response = createClient().getCommonResponse(request);
            JsonNode root = objectMapper.readTree(response.getData());
            JsonNode array = root.path("DNAResult").path("VideoDNA");
            if (!array.isArray()) {
                return List.of();
            }
            List<DnaMatchResult> results = new ArrayList<>();
            for (JsonNode item : array) {
                int score = new BigDecimal(item.path("Similarity").asText("0"))
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(0, java.math.RoundingMode.HALF_UP)
                        .intValue();
                JsonNode detail = item.path("Detail").isArray() && !item.path("Detail").isEmpty()
                        ? item.path("Detail").get(0) : null;
                int inputStart = parseInt(detail == null ? null : detail.path("Input").path("Start").asText(null));
                int inputDuration = parseInt(detail == null ? null : detail.path("Input").path("Duration").asText(null));
                results.add(new DnaMatchResult(
                        item.path("PrimaryKey").asText("unknown-primary-key"),
                        score,
                        inputStart,
                        inputStart + inputDuration
                ));
            }
            return results;
        } catch (Exception e) {
            return List.of();
        }
    }

    private Optional<JobStatusResult> queryMpsDnaJobStatus(String providerJobId, AliyunVideoAiProperties.RpcConfig dna) {
        CommonRequest request = createBaseRequest(dna.getDomain(), dna.getVersion(), "QueryFpShotJobList");
        request.putQueryParameter("JobIds", providerJobId);
        try {
            CommonResponse response = createClient().getCommonResponse(request);
            JsonNode root = objectMapper.readTree(response.getData());
            JsonNode jobs = root.path("FpShotJobList").path("FpShotJob");
            if (!jobs.isArray() || jobs.isEmpty()) {
                return Optional.empty();
            }
            JsonNode first = jobs.get(0);
            return Optional.of(new JobStatusResult(
                    TaskType.DNA,
                    first.path("State").asText(),
                    first.path("Code").asText(),
                    first.path("Message").asText()
            ));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private List<DnaMatchResult> queryMpsDnaResult(String providerJobId, AliyunVideoAiProperties.RpcConfig dna) {
        if (isBlank(providerJobId) || providerJobId.startsWith("unknown-job-")) {
            return List.of();
        }
        CommonRequest request = createBaseRequest(dna.getDomain(), dna.getVersion(), "QueryFpShotJobList");
        request.putQueryParameter("JobIds", providerJobId);
        try {
            CommonResponse response = createClient().getCommonResponse(request);
            JsonNode root = objectMapper.readTree(response.getData());
            JsonNode jobs = root.path("FpShotJobList").path("FpShotJob");
            if (!jobs.isArray() || jobs.isEmpty()) {
                return List.of();
            }
            JsonNode first = jobs.get(0);
            if (!"Success".equalsIgnoreCase(first.path("State").asText())) {
                return List.of();
            }
            JsonNode shotArray = first.path("FpShotResult").path("FpShots").path("FpShot");
            if (!shotArray.isArray()) {
                return List.of();
            }
            List<DnaMatchResult> results = new ArrayList<>();
            for (JsonNode shot : shotArray) {
                int score = new BigDecimal(shot.path("Similarity").asText("0"))
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(0, java.math.RoundingMode.HALF_UP)
                        .intValue();
                JsonNode firstSlice = shot.path("FpShotSlices").path("FpShotSlice").isArray()
                        && !shot.path("FpShotSlices").path("FpShotSlice").isEmpty()
                        ? shot.path("FpShotSlices").path("FpShotSlice").get(0) : null;
                int inputStart = parseInt(firstSlice == null ? null : firstSlice.path("Input").path("Start").asText(null));
                int inputDuration = parseInt(firstSlice == null ? null : firstSlice.path("Input").path("Duration").asText(null));
                results.add(new DnaMatchResult(
                        shot.path("PrimaryKey").asText("unknown-primary-key"),
                        score,
                        inputStart,
                        inputStart + inputDuration
                ));
            }
            return results;
        } catch (Exception e) {
            return List.of();
        }
    }

    private void submitMpsDnaJobRequest(CommonRequest request,
                                        AliyunVideoAiProperties.RpcConfig rpc,
                                        String fileUrl) {
        if (isBlank(rpc.getConfig())) {
            throw new IllegalStateException("aliyun DNA SubmitFpShotJob requires FpShotConfig json in video-ai.aliyun.dna.config");
        }
        request.putQueryParameter("Input", buildMpsInput(fileUrl));
        request.putQueryParameter("FpShotConfig", rpc.getConfig());
    }

    private String buildMpsInput(String fileUrl) {
        if (isBlank(fileUrl)) {
            throw new IllegalStateException("fileUrl cannot be blank for SubmitFpShotJob");
        }
        if (fileUrl.startsWith("mediaId:")) {
            String mediaId = parseMediaId(fileUrl);
            return "{\"MediaId\":\"" + escapeJson(mediaId) + "\"}";
        }
        if (fileUrl.startsWith("{")) {
            return fileUrl;
        }
        if (fileUrl.startsWith("http://") || fileUrl.startsWith("https://")) {
            return fileUrl;
        }
        throw new IllegalStateException("unsupported fileUrl format for SubmitFpShotJob, use mediaId:<id>, http(s) url, or Input json");
    }

    private void submitVodAiJobRequest(CommonRequest request,
                                       AliyunVideoAiProperties.RpcConfig rpc,
                                       String taskId,
                                       String assetId,
                                       String fileUrl) {
        String mediaId = parseMediaId(fileUrl);
        if (isBlank(mediaId)) {
            throw new IllegalStateException("SubmitAIJob requires mediaId. use fileUrl format mediaId:<your-media-id>");
        }
        request.putQueryParameter("MediaId", mediaId);
        if (!isBlank(rpc.getTypes())) {
            request.putQueryParameter("Types", rpc.getTypes());
        }
        if (!isBlank(rpc.getConfig())) {
            request.putQueryParameter("Config", rpc.getConfig());
        }
        request.putQueryParameter(
                "UserData",
                "{\"taskId\":\"" + escapeJson(taskId) + "\",\"assetId\":\"" + escapeJson(assetId) + "\",\"callbackToken\":\"" + escapeJson(properties.getCallbackToken()) + "\"}"
        );
    }

    private String parseMediaId(String fileUrl) {
        if (isBlank(fileUrl)) {
            return null;
        }
        String prefix = "mediaId:";
        if (fileUrl.startsWith(prefix)) {
            return fileUrl.substring(prefix.length()).trim();
        }
        return null;
    }

    private String escapeJson(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void validateRpcConfig(AliyunVideoAiProperties.RpcConfig rpc, String type) {
        if (isBlank(properties.getAccessKeyId()) || isBlank(properties.getAccessKeySecret())) {
            throw new IllegalStateException("aliyun access key is required when video-ai.aliyun.enabled=true");
        }
        if (isBlank(rpc.getDomain()) || isBlank(rpc.getVersion()) || isBlank(rpc.getAction())) {
            throw new IllegalStateException("aliyun " + type + " rpc config is incomplete");
        }
        if ("SubmitAIJob".equalsIgnoreCase(rpc.getAction()) && isBlank(rpc.getTypes())) {
            throw new IllegalStateException("aliyun " + type + " rpc types is required for SubmitAIJob");
        }
    }

    private IAcsClient createClient() {
        IClientProfile profile = DefaultProfile.getProfile(
                properties.getRegionId(),
                properties.getAccessKeyId(),
                properties.getAccessKeySecret()
        );
        return new DefaultAcsClient(profile);
    }

    private CommonRequest createBaseRequest(String domain, String version, String action) {
        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain(domain);
        request.setSysVersion(version);
        request.setSysAction(action);
        return request;
    }

    private String parseJobId(String responseData) {
        try {
            JsonNode root = objectMapper.readTree(responseData);
            String id = findJobId(root);
            if (!isBlank(id)) {
                return id;
            }
        } catch (Exception ignored) {
            // Fallback below.
        }
        return "unknown-job-" + UUID.randomUUID();
    }

    private String findJobId(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isObject()) {
            if (node.has("JobId") && !node.path("JobId").asText().isBlank()) {
                return node.path("JobId").asText();
            }
            var fields = node.fields();
            while (fields.hasNext()) {
                var entry = fields.next();
                String child = findJobId(entry.getValue());
                if (!isBlank(child)) {
                    return child;
                }
            }
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                String child = findJobId(item);
                if (!isBlank(child)) {
                    return child;
                }
            }
        }
        return null;
    }

    private int parseInt(String value) {
        if (isBlank(value)) {
            return 0;
        }
        return new BigDecimal(value).setScale(0, java.math.RoundingMode.HALF_UP).intValue();
    }

    private TaskType mapTaskType(String type) {
        if ("AIVideoTag".equalsIgnoreCase(type)) {
            return TaskType.TAG;
        }
        return TaskType.DNA;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
