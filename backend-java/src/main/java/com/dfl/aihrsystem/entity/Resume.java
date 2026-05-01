package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Resume {
    /**
     * 简历ID，主键
     */
    private Long id;

    /**
     * 用户ID，关联用户表
     */
    @JsonProperty("user_id")
    private Long userId;

    /**
     * 简历文件存储URL
     */
    @JsonProperty("file_url")
    private String fileUrl;

    /**
     * 简历解析后的纯文本内容
     */
    @JsonProperty("parsed_text")
    private String parsedText;

    /**
     * 简历状态 (e.g., PARSING, PROCESSING, COMPLETED,FAILED)
     */
    private String status;

    /**
     * 上传及创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 文件名
     */
    @JsonProperty("file_name")
    private String fileName;

    /**
     * 文件hash值，用来去重
     */
    @JsonProperty("file_hash")
    private String fileHash;

    /**
     * 重试次数
     */
    @JsonProperty("retry_count")
    private Integer retryCount;


    /**
     * 当status是FAILED会有错误信息
     */
    @JsonProperty("error_message")
    private String errorMessage;
}
