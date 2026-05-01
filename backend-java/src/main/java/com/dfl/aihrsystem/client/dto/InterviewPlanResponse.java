package com.dfl.aihrsystem.client.dto;

import lombok.Data;

import java.util.List;

@Data
public class InterviewPlanResponse {

    private List<Question> questions;

    @Data
    public static class Question {
        private String id;
        private String question;
        private String type;
        private String knowledge;
    }
}
