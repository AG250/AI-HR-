package com.dfl.aihrsystem.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InterviewMessageVO {

    private Long id;

    @JsonProperty("session_id")
    private String sessionId;

    @JsonProperty("question_id")
    private Long questionId;

    private String role;

    private String content;

    @JsonProperty("message_type")
    private String messageType;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

}
