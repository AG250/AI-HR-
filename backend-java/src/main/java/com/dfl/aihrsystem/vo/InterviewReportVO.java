package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewReportVO {

    private String summary;
    private String strengths;
    private String weaknesses;
    private String suggestions;

    @JsonProperty("report_file_url")
    private String reportFileUrl;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
