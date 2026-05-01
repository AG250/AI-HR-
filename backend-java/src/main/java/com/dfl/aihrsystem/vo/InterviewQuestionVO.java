package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class InterviewQuestionVO {

    @JsonProperty("question_id")
    private Long questionId;

    @JsonProperty("question_text")
    private String questionText;
}
