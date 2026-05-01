package com.dfl.aihrsystem.vo;

import com.dfl.aihrsystem.client.dto.ResumeAnalysisResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ResumeAnalysisHistoryVO {

    /**
     * 分析ID
     */
    private Long id;

    /**
     * 分析时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 分析结果
     */
    private ResumeAnalysisResponse analysis;

}