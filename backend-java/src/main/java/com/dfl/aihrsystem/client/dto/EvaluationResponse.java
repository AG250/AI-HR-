package com.dfl.aihrsystem.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class EvaluationResponse {

    @JsonProperty("total_score")
    private int totalScore;

    private Map<String, Integer> dimensions;

    private String feedback;

    private List<String> strengths;

    private List<String> weaknesses;
}
