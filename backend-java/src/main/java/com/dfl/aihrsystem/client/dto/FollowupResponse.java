package com.dfl.aihrsystem.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class FollowupResponse {

    @JsonProperty("followup_question")
    private String followupQuestion;
}
