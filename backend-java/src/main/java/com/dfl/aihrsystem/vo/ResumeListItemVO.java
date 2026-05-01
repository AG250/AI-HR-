package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumeListItemVO {

    /**
     * 简历ID
     */
    private Long id;

    /**
     * 文件名
     */
    @JsonProperty("file_name")
    private String fileName;

    /**
     * 简历状态
     * PENDING / PROCESSING / COMPLETED / FAILED
     */
    private String status;

    /**
     * 创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 分析次数
     */
    @JsonProperty("analysis_count")
    private Integer analysisCount;

    /**
     * 最后分析时间
     */
    @JsonProperty("last_analysis_time")
    private LocalDateTime lastAnalysisTime;

}
