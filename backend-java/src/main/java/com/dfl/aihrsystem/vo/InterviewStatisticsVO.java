package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class InterviewStatisticsVO {

    @JsonProperty("total_interviews")
    private Integer totalInterviews;

    @JsonProperty("completed_interviews")
    private Integer completedInterviews;

    @JsonProperty("in_progress_interviews")
    private Integer inProgressInterviews;

    @JsonProperty("created_interviews")
    private Integer createdInterviews;

    @JsonProperty("total_questions")
    private Integer totalQuestions;

    @JsonProperty("total_answers")
    private Integer totalAnswers;

    @JsonProperty("average_score")
    private Double averageScore;

    @JsonProperty("highest_score")
    private Double highestScore;

    @JsonProperty("lowest_score")
    private Double lowestScore;

    @JsonProperty("status_distribution")
    private Map<String, Integer> statusDistribution;

}
