package com.dfl.aihrsystem.vo;

import com.dfl.aihrsystem.client.dto.EvaluationResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AnswerResponseVO {

    private EvaluationResponse evaluation;

    @JsonProperty("next_question")
    private InterviewQuestionVO nextQuestion;
}
