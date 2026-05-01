package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewQuestion {

    /**
     * 问题ID
     */
    private Long id;

    /**
     * 会话ID
     */
    @JsonProperty("session_id")
    private String sessionId;

    /**
     * 问题内容
     */
    @JsonProperty("question_text")
    private String questionText;

    /**
     * 问题类型
     */
    @JsonProperty("question_type")
    private String questionType;

    /**
     * 知识点
     */
    @JsonProperty("knowledge_point")
    private String knowledgePoint;

    /**
     * 追问来源问题
     */
    @JsonProperty("parent_question_id")
    private Long parentQuestionId;

    /**
     * 创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 问题顺序
     */
    @JsonProperty("question_order")
    private Integer questionOrder;

    /**
     * 是否追问: 0主问题 1追问
     */
    @JsonProperty("is_followup")
    private Integer isFollowup;
}
