package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class InterviewSessionVO {

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("first_question")
    private InterviewQuestionVO firstQuestion;
}
