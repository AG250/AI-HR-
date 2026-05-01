package com.dfl.aihrsystem.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ResumeAnalysisRequest {
    @JsonProperty("resume_text")
    private String resumeText;
}
