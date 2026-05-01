package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewSession {
    /**
     * 面试会话ID，主键
     */
    private String id;

    /**
     * 用户ID
     */
    @JsonProperty("user_id")
    private Long userId;

    /**
     * 简历ID
     */
    @JsonProperty("resume_id")
    private Long resumeId;

    /**
     * 关联的简历分析ID
     */
    @JsonProperty("resume_analysis_id")
    private Long resumeAnalysisId;

    /**
     * 面试状态 (e.g., STARTED, IN_PROGRESS, FINISHED)
     */
    private String status;

    /**
     * 面试开始时间
     */
    @JsonProperty("start_time")
    private LocalDateTime startTime;

    /**
     * 面试结束时间
     */
    @JsonProperty("end_time")
    private LocalDateTime endTime;

    /**
     * 记录创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 当前问题ID
     */
    @JsonProperty("current_question_id")
    private Long currentQuestionId;
}
