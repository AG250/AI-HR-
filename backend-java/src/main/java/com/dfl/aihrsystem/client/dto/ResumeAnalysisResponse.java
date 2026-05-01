package com.dfl.aihrsystem.client.dto;

import lombok.Data;

import java.util.List;

@Data
public class ResumeAnalysisResponse {
    private List<String> skills;
    private List<Experience> experience;
    private List<Project> projects;
    private List<String> strengths;
    private List<String> weaknesses;
}