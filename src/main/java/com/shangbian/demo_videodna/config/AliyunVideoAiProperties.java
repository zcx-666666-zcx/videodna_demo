package com.shangbian.demo_videodna.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "video-ai.aliyun")
public class AliyunVideoAiProperties {

    private boolean enabled = false;
    private String accessKeyId;
    private String accessKeySecret;
    private String regionId = "cn-shanghai";
    private String providerName = "ALIYUN";
    private String callbackToken = "change-me";
    private RpcConfig dna = new RpcConfig();
    private RpcConfig tag = new RpcConfig();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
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

    public RpcConfig getDna() {
        return dna;
    }

    public void setDna(RpcConfig dna) {
        this.dna = dna;
    }

    public RpcConfig getTag() {
        return tag;
    }

    public void setTag(RpcConfig tag) {
        this.tag = tag;
    }

    public static class RpcConfig {
        private String domain;
        private String version;
        private String action;
        private String types;
        private String config;

        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getAction() {
            return action;
        }

        public void setAction(String action) {
            this.action = action;
        }

        public String getTypes() {
            return types;
        }

        public void setTypes(String types) {
            this.types = types;
        }

        public String getConfig() {
            return config;
        }

        public void setConfig(String config) {
            this.config = config;
        }
    }
}
