package com.shangbian.demo_videodna.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shangbian.demo_videodna.config.VolcVideoAiProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class VolcVideoUnderstandingProvider {

    private final VolcVideoAiProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public VolcVideoUnderstandingProvider(VolcVideoAiProperties properties) {
        this.properties = properties;
    }

    public String providerName() {
        return properties.getProviderName();
    }

    public String submitUnderstandingJob(String ossSignedUrl, String fileName, String prompt, String callbackArgs) {
        if (!properties.isEnabled()) {
            return "mock-run-" + UUID.randomUUID();
        }
        if (isBlank(properties.getAccessKey()) || isBlank(properties.getSecretKey())) {
            throw new IllegalStateException("volc access key/secret key is required when video-ai.volc.enabled=true");
        }
        String body = buildStartExecutionBody(ossSignedUrl, fileName, prompt, callbackArgs);
        String url = properties.getHost() + "?Action=StartExecution&Version=" + properties.getVersion();
        String response = postJson(url, body);
        return parseRunId(response);
    }

    public ExecutionQueryResult queryExecution(String runId) {
        if (!properties.isEnabled() || isBlank(runId) || runId.startsWith("mock-run-")) {
            return new ExecutionQueryResult("Processing", "", "", "");
        }
        String url = properties.getHost() + "?Action=GetExecution&Version=" + properties.getVersion();
        Map<String, Object> body = Map.of("RunId", runId);
        String response = postJson(url, writeJson(body));
        return parseExecution(response);
    }

    private String buildStartExecutionBody(String ossSignedUrl, String fileName, String prompt, String callbackArgs) {
        String finalPrompt = isBlank(prompt) ? properties.getPrompt() : prompt;
        Map<String, Object> directUrl = new HashMap<>();
        directUrl.put("FileName", fileName);
        // 火山文档字段对外描述偏向 VOD 内部文件，这里保留 URL 字段用于验证 OSS 签名地址直连可行性。
        directUrl.put("Url", ossSignedUrl);

        Map<String, Object> model = new HashMap<>();
        if (!isBlank(properties.getDoubaoVisionEndpoint())) {
            model.put("DoubaoVisionEndpoint", properties.getDoubaoVisionEndpoint());
        }
        if (!isBlank(properties.getDoubaoTextEndpoint())) {
            model.put("DoubaoTextEndpoint", properties.getDoubaoTextEndpoint());
        }
        if (!isBlank(properties.getAsrAppId())) {
            model.put("AsrAppId", properties.getAsrAppId());
            model.put("AsrAppType", properties.getAsrAppType());
        }
        if (model.isEmpty()) {
            throw new IllegalStateException("volc model config is required: doubao endpoint and asr app id");
        }

        Map<String, Object> vision = new HashMap<>();
        vision.put("Prompt", finalPrompt);
        vision.put("Model", model);

        Map<String, Object> task = new HashMap<>();
        task.put("Type", properties.getTaskType());
        task.put("Vision", vision);

        Map<String, Object> operation = new HashMap<>();
        operation.put("Type", "Task");
        operation.put("Task", task);

        Map<String, Object> control = new HashMap<>();
        control.put("ClientToken", UUID.randomUUID().toString().replace("-", ""));
        if (!isBlank(callbackArgs)) {
            control.put("CallbackArgs", callbackArgs);
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("Input", Map.of("Type", "DirectUrl", "DirectUrl", directUrl));
        payload.put("Operation", operation);
        payload.put("Control", control);
        return writeJson(payload);
    }

    private String postJson(String url, String body) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("X-Volc-AccessKey", properties.getAccessKey())
                .header("X-Volc-SecretKey", properties.getSecretKey())
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("volc api failed: status=" + response.statusCode() + ", body=" + response.body());
            }
            return response.body();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("volc api interrupted", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("volc api request failed", ex);
        }
    }

    private String parseRunId(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            String runId = root.path("Result").path("RunId").asText();
            if (isBlank(runId)) {
                runId = root.path("RunId").asText();
            }
            if (isBlank(runId)) {
                throw new IllegalStateException("volc response missing RunId: " + response);
            }
            return runId;
        } catch (IOException ex) {
            throw new IllegalStateException("volc response parse error", ex);
        }
    }

    private ExecutionQueryResult parseExecution(String response) {
        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode result = root.path("Result");
            String status = result.path("Status").asText("Processing");
            String code = result.path("Code").asText("");
            String message = result.path("Message").asText("");
            JsonNode output = result.path("Output").path("Task");
            String content = output.path("Vision").path("Content").asText("");
            if (isBlank(content)) {
                content = output.path("VideoUnderstanding").path("Content").asText("");
            }
            return new ExecutionQueryResult(status, content, code, message);
        } catch (IOException ex) {
            throw new IllegalStateException("volc execution response parse error", ex);
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (IOException ex) {
            throw new IllegalStateException("json serialization failed", ex);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public record ExecutionQueryResult(
            String status,
            String content,
            String code,
            String message
    ) {}
}
