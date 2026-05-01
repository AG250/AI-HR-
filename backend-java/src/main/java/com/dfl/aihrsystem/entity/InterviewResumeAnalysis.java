package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewResumeAnalysis {
    /**
     * 简历分析ID，主键
     */
    private Long id;

    /**
     * AI对简历的分析结果，JSON格式字符串
     */
    @JsonProperty("analysis_json")
    private String analysisJson;

    /**
     * 分析记录创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 简历id
     */
    @JsonProperty("resume_id")
    private Long resumeId;
}
