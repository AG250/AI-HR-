package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewListItemVO {

    /**
     * 面试会话ID
     */
    @JsonProperty("session_id")
    private String sessionId;

    /**
     * 简历ID
     */
    @JsonProperty("resume_id")
    private Long resumeId;

    /**
     * 简历名称
     */
    @JsonProperty("resume_name")
    private String resumeName;

    /**
     * 面试状态
     * CREATED / IN_PROGRESS / COMPLETED
     */
    private String status;

    /**
     * 问题数量
     */
    @JsonProperty("question_count")
    private Integer questionCount;

    /**
     * 回答数量
     */
    @JsonProperty("answer_count")
    private Integer answerCount;

    /**
     * 平均评分
     */
    @JsonProperty("average_score")
    private Double averageScore;

    /**
     * 开始时间
     */
    @JsonProperty("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @JsonProperty("end_time")
    private LocalDateTime endTime;

}