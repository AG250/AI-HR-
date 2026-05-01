package com.dfl.aihrsystem.client;

import com.dfl.aihrsystem.client.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class AIInterviewClient {

    private final RestTemplate restTemplate;
    private final String aiServiceUrl;

    public AIInterviewClient(RestTemplate restTemplate, @Value("${ai.service.url:http://localhost:8000}") String aiServiceUrl) {
        this.restTemplate = restTemplate;
        this.aiServiceUrl = aiServiceUrl;
    }

    private <T> T post(String path, Object request, Class<T> responseClass) {
        String url = aiServiceUrl + path;
        return restTemplate.postForObject(url, request, responseClass);
    }

    public ResumeAnalysisResponse analyzeResume(ResumeAnalysisRequest request) {
        return post("/agent/resume/analyze", request, ResumeAnalysisResponse.class);
    }

    public InterviewPlanResponse planInterview(InterviewPlanRequest request) {
        return post("/agent/interview/plan", request, InterviewPlanResponse.class);
    }

    public EvaluationResponse evaluateAnswer(EvaluationRequest request) {
        return post("/agent/answer/evaluate", request, EvaluationResponse.class);
    }

    public FollowupResponse getFollowupQuestion(FollowupRequest request) {
        return post("/agent/followup/generate", request, FollowupResponse.class);
    }

    public SummaryResponse getSummary(SummaryRequest request) {
        return post("/agent/interview/summarize", request, SummaryResponse.class);
    }
}
