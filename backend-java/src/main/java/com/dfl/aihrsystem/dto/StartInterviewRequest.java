package com.dfl.aihrsystem.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class StartInterviewRequest {

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("resume_id")
    private Long resumeId;

    // 可以添加其他参数，例如面试岗位、难度等
    private String position;
    private String difficulty;
}
