package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewReport {
    /**
     * 报告ID，主键
     */
    private Long id;

    /**
     * 面试会话ID
     */
    @JsonProperty("session_id")
    private String sessionId;

    /**
     * 综合总结
     */
    private String summary;

    /**
     * 优点分析
     */
    private String strengths;

    /**
     * 待提升点分析
     */
    private String weaknesses;

    /**
     * 完整报告文件URL
     */
    @JsonProperty("report_file_url")
    private String reportFileUrl;

    /**
     * 报告生成时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 改进建议
     */
    private String suggestions;
}
