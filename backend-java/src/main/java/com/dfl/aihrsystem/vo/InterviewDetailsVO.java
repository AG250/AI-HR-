package com.dfl.aihrsystem.vo;

import com.dfl.aihrsystem.entity.InterviewEvaluation;
import com.dfl.aihrsystem.entity.InterviewMessage;
import com.dfl.aihrsystem.entity.InterviewQuestion;
import lombok.Data;

import java.util.List;

@Data
public class InterviewDetailsVO {

    private List<InterviewQuestion> questions;
    private List<InterviewMessage> messages;
    private List<InterviewEvaluation> evaluations;
}
