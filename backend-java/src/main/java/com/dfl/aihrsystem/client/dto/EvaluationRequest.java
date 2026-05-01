package com.dfl.aihrsystem.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EvaluationRequest {

    private String question;

    private String answer;

    @JsonProperty("resume_context")
    private ResumeAnalysisResponse resumeContext;
}
