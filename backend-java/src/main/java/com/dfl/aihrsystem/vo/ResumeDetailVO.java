package com.dfl.aihrsystem.vo;

import com.dfl.aihrsystem.client.dto.ResumeAnalysisResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResumeDetailVO {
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
     * 文件URL
     */
    @JsonProperty("file_url")
    private String fileUrl;

    /**
     * 解析文本
     */
    @JsonProperty("parsed_text")
    private String parsedText;

    /**
     * 状态
     */
    private String status;

    /**
     * 上传时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 重试次数
     */
    @JsonProperty("retry_count")
    private Integer retryCount;

    /**
     * 错误信息
     */
    @JsonProperty("error_message")
    private String errorMessage;

    /**
     * 最新分析结果
     */
    @JsonProperty("last_analysis")
    private ResumeAnalysisResponse latestAnalysis;

    /**
     * 分析历史
     */
    @JsonProperty("analysis_history")
    private List<ResumeAnalysisHistoryVO> analysisHistory;
}
