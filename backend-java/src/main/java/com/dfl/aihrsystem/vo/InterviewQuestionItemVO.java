package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class InterviewQuestionItemVO {

    @JsonProperty("question_id")
    private Long questionId;

    @JsonProperty("question_text")
    private String questionText;

    @JsonProperty("question_type")
    private String questionType;

    @JsonProperty("knowledge_point")
    private String knowledgePoint;

    @JsonProperty("question_order")
    private Integer questionOrder;

    @JsonProperty("is_followup")
    private Boolean isFollowup;

    @JsonProperty("parent_question_id")
    private Long parentQuestionId;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    private String answer;

    private Integer score;

    private String feedback;

    private Map<String, Integer> dimensions;

}
