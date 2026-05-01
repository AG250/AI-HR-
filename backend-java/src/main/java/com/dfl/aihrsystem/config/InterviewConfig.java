package com.dfl.aihrsystem.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "interview")
public class InterviewConfig {

    private int questionCount = 5;

    private int maxFollowupCount = 3;
}
