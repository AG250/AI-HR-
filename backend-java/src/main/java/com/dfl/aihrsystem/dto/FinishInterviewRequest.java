package com.dfl.aihrsystem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FinishInterviewRequest {
    @JsonProperty("interview_id")
    private String interviewId;
}
