package com.dfl.aihrsystem.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class KbDetailVO extends KbSummaryVO {
    private Long fileSize;
    private String storageUrl;
    private Integer chunkCount;
    private String vectorError;
    private LocalDateTime lastAccessedAt;
}