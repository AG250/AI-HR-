package com.dfl.aihrsystem.client.dto;

import com.dfl.aihrsystem.entity.InterviewEvaluation;
import com.dfl.aihrsystem.entity.InterviewMessage;
import lombok.Data;

import java.util.List;

@Data
public class SummaryRequest {

    private List<InterviewMessage> history;
    private List<InterviewEvaluation> evaluations;
}
