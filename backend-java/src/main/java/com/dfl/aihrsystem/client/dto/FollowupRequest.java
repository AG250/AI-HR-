package com.dfl.aihrsystem.client.dto;

import lombok.Data;

@Data
public class FollowupRequest {

    private String question;
    private String answer;
    private EvaluationResponse evaluation;
}
