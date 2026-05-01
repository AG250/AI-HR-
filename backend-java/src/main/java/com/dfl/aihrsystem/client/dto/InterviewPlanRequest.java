package com.dfl.aihrsystem.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class InterviewPlanRequest {

    private String position;

    private String difficulty;

    @JsonProperty("question_count")
    private int questionCount;

    @JsonProperty("resume_analysis")
    private ResumeAnalysisResponse resumeAnalysis;
}
