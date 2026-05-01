package com.dfl.aihrsystem.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InterviewMessage {
    /**
     * 消息ID，主键
     */
    private Long id;

    /**
     * 面试会话ID
     */
    @JsonProperty("session_id")
    private String sessionId;

    /**
     * 问题ID（如果适用）
     */
    @JsonProperty("question_id")
    private Long questionId;

    /**
     * 角色 (AI, USER, SYSTEM)
     */
    private String role;

    /**
     * 消息内容（问题或回答）
     */
    private String content;

    /**
     * 消息创建时间
     */
    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    /**
     * 消息类型 (QUESTION/ANSWER/FOLLOWUP/EVALUATION)
     */
    @JsonProperty("message_type")
    private String messageType;

    /**
     * 扩展数据（evaluation等）
     */
    @JsonProperty("extra_data")
    private String extraData;
}
