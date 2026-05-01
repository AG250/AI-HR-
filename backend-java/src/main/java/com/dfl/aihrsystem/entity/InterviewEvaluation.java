package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewEvaluation {
    /**
     * 评估ID，主键
     */
    private Long id;

    /**
     * 面试会话ID
     */
    @JsonProperty("session_id")
    private String sessionId;

    /**
     * 问题ID
     */
    @JsonProperty("question_id")
    private Long questionId;

    /**
     * 具体问题内容
     */
    private String question;

    /**
     * 用户的回答
     */
    private String answer;

    /**
     * AI评分
     */
    private Integer score;

    /**
     * AI反馈和评估
     */
    private String feedback;

    /**
     * 记录创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 项目经验评分
     */
    @JsonProperty("project_experience")
    private Integer projectExperience;

    /**
     * 技术匹配度评分
     */
    @JsonProperty("skill_match")
    private Integer skillMatch;

    /**
     * 内容完整性评分
     */
    @JsonProperty("content_completeness")
    private Integer contentCompleteness;

    /**
     * 结构清晰度评分
     */
    @JsonProperty("structure_clarity")
    private Integer structureClarity;

    /**
     * 表达专业性评分
     */
    @JsonProperty("expression_professional")
    private Integer expressionProfessional;

    /**
     * 关联回答消息ID
     */
    @JsonProperty("message_id")
    private Long messageId;
}
