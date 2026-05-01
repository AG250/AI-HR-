package com.dfl.aihrsystem.client.dto;

import lombok.Data;

import java.util.List;

@Data
public class SummaryResponse {

    private String summary;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<String> suggestions;
}
