package com.dfl.aihrsystem.entity;

import com.dfl.aihrsystem.constant.AnalyzeStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识库实体
 */

@Data
public class KnowledgeBaseEntity {


    private Long id;

    // 文件内容的SHA-256哈希值，用于去重
    private String fileHash;

    // 知识库名称（用户自定义或从文件名提取）
    private String name;

    // 分类/分组（如"Java面试"、"项目文档"等）
    private String category;

    // 原始文件名
    private String originalFilename;
    
    // 文件大小（字节）
    private Long fileSize;
    
    // 文件类型
    private String contentType;
    
    // RustFS存储的文件Key
    private String storageKey;
    
    // RustFS存储的文件URL
    private String storageUrl;
    
    // 上传时间
    private LocalDateTime uploadedAt;
    
    // 最后访问时间
    private LocalDateTime lastAccessedAt;
    
    // 访问次数
    private Integer accessCount = 0;
    
    // 问题数量（用户针对此知识库提问的次数）
    private Integer questionCount = 0;

    // 向量化状态（新上传时为 PENDING，异步处理完成后变为 COMPLETED）
    private String vectorStatus = AnalyzeStatus.ANALYZE_PENDING;

    // 向量化错误信息（失败时记录）
    private String vectorError;

    // 向量分块数量
    private Integer chunkCount = 0;
    

}

