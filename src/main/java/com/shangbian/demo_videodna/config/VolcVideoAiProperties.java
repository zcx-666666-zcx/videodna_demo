package com.shangbian.demo_videodna.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "video-ai.volc")
public class VolcVideoAiProperties {

    private boolean enabled = false;
    private String providerName = "VOLCENGINE";
    private String callbackToken = "change-me";
    private String accessKey;
    private String secretKey;
    private String host = "https://vod.volcengineapi.com";
    private String version = "2025-01-01";
    private String taskType = "Vision";
    private String prompt = "请总结视频内容，并输出主题、场景、人物、动作、情绪和建议标签。";
    private String doubaoVisionEndpoint;
    private String doubaoTextEndpoint;
    private String asrAppId;
    private String asrAppType = "volc.bigasr.sauc.duration";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getCallbackToken() {
        return callbackToken;
    }

    public void setCallbackToken(String callbackToken) {
        this.callbackToken = callbackToken;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getDoubaoVisionEndpoint() {
        return doubaoVisionEndpoint;
    }

    public void setDoubaoVisionEndpoint(String doubaoVisionEndpoint) {
        this.doubaoVisionEndpoint = doubaoVisionEndpoint;
    }

    public String getDoubaoTextEndpoint() {
        return doubaoTextEndpoint;
    }

    public void setDoubaoTextEndpoint(String doubaoTextEndpoint) {
        this.doubaoTextEndpoint = doubaoTextEndpoint;
    }

    public String getAsrAppId() {
        return asrAppId;
    }

    public void setAsrAppId(String asrAppId) {
        this.asrAppId = asrAppId;
    }

    public String getAsrAppType() {
        return asrAppType;
    }

    public void setAsrAppType(String asrAppType) {
        this.asrAppType = asrAppType;
    }
}
