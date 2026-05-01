package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Map;

@Data
public class InterviewScoreSummaryVO {

    @JsonProperty("average_score")
    private Double averageScore;

    @JsonProperty("total_score")
    private Integer totalScore;

    @JsonProperty("evaluation_count")
    private Integer evaluationCount;

    @JsonProperty("avg_project_experience")
    private Double avgProjectExperience;

    @JsonProperty("avg_skill_match")
    private Double avgSkillMatch;

    @JsonProperty("avg_content_completeness")
    private Double avgContentCompleteness;

    @JsonProperty("avg_structure_clarity")
    private Double avgStructureClarity;

    @JsonProperty("avg_expression_professional")
    private Double avgExpressionProfessional;

    @JsonProperty("score_distribution")
    private Map<Integer, Integer> scoreDistribution;

}
