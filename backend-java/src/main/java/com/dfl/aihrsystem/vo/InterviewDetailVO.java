package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class InterviewDetailVO {

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("resume_id")
    private Long resumeId;

    @JsonProperty("resume_name")
    private String resumeName;

    @JsonProperty("resume_file_url")
    private String resumeFileUrl;

    private String status;

    @JsonProperty("start_time")
    private LocalDateTime startTime;

    @JsonProperty("end_time")
    private LocalDateTime endTime;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("question_count")
    private Integer questionCount;

    @JsonProperty("answer_count")
    private Integer answerCount;

    @JsonProperty("average_score")
    private Double averageScore;

    private List<InterviewQuestionItemVO> questions;

    private List<InterviewMessageVO> messages;

    @JsonProperty("score_summary")
    private InterviewScoreSummaryVO scoreSummary;

    private InterviewReportVO report;

}
