package com.dfl.aihrsystem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AnswerRequest {
    @JsonProperty("interview_id")
    private String interviewId;

    @JsonProperty("question_id")
    private Long questionId;

    private String answer;
}
