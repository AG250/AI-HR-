package com.dfl.aihrsystem.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
public class KbSummaryVO {
    private Long id;
    private String name;
    private String category;
    private String contentType;
    private String vectorStatus;
    private LocalDateTime uploadedAt;
    private Integer questionCount;
}