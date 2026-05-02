package com.shangbian.demo_videodna.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
        AliyunVideoAiProperties.class,
        VolcVideoAiProperties.class
})
public class VideoAiConfig {
}
