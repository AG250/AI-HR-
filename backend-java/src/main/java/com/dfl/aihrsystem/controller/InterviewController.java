package com.dfl.aihrsystem.controller;

import com.dfl.aihrsystem.common.ApiResponse;
import com.dfl.aihrsystem.dto.AnswerRequest;
import com.dfl.aihrsystem.dto.StartInterviewRequest;
import com.dfl.aihrsystem.service.InterviewService;
import com.dfl.aihrsystem.vo.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    private final InterviewService interviewService;

    @Autowired
    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    /**
     * 创建一个新的面试会话
     * @param request 包含用户ID, 简历ID, 岗位等信息
     * @return 包含会话ID和第一个问题的响应
     */
    @PostMapping("/sessions")
    public ApiResponse<InterviewSessionVO> createInterviewSession(@RequestBody StartInterviewRequest request) {
        InterviewSessionVO sessionVO = interviewService.createInterviewSession(request);
        return ApiResponse.success(sessionVO);
    }

    /**
     * 获取当前面试问题
     * @param sessionId 面试会话ID
     * @return 当前问题
     */
    @GetMapping("/sessions/{sessionId}/question")
    public ApiResponse<InterviewQuestionVO> getCurrentQuestion(@PathVariable String sessionId) {
        InterviewQuestionVO questionVO = interviewService.getCurrentQuestion(sessionId);
        return ApiResponse.success(questionVO);
    }

    /**
     * 提交答案
     * @param sessionId 面试会话ID
     * @param request 包含问题ID和答案
     * @return 包含评估和下一个问题的响应
     */
    @PostMapping("/sessions/{sessionId}/answers")
    public ApiResponse<AnswerResponseVO> submitAnswer(@PathVariable String sessionId, @RequestBody AnswerRequest request) {
        AnswerResponseVO answerResponseVO = interviewService.submitAnswer(sessionId, request);
        return ApiResponse.success(answerResponseVO);
    }

    /**
     * 生成面试报告
     * @param sessionId 面试会话ID
     * @return 面试报告
     */
    @GetMapping("/sessions/{sessionId}/report")
    public ApiResponse<InterviewReportVO> generateReport(@PathVariable String sessionId) throws JsonProcessingException {
        InterviewReportVO reportVO = interviewService.generateReport(sessionId);
        return ApiResponse.success(reportVO);
    }

    /**
     * 获取面试详情
     * @param sessionId 面试会话ID
     * @return 包含所有问题、消息和评估的面试详情
     */
    @GetMapping("/sessions/{sessionId}/details")
    public ApiResponse<InterviewDetailsVO> getInterviewDetails(@PathVariable String sessionId) {
        InterviewDetailsVO detailsVO = interviewService.getInterviewDetails(sessionId);
        return ApiResponse.success(detailsVO);
    }

    /**
     * 获取面试列表
     * @param userId 用户ID（可选）
     * @param status 面试状态（可选）
     * @param resumeId 简历ID（可选）
     * @return 面试列表
     */
    @GetMapping("/sessions")
    public ApiResponse<List<InterviewListItemVO>> getInterviewList(
        @RequestParam(required = false) Long userId,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long resumeId
    ) {
        List<InterviewListItemVO> list = interviewService.getInterviewList(userId, status, resumeId);
        return ApiResponse.success(list);
    }

    /**
     * 获取面试详情（包含完整信息）
     * @param sessionId 面试会话ID
     * @return 面试详情
     */
    @GetMapping("/sessions/{sessionId}/detail")
    public ApiResponse<InterviewDetailVO> getInterviewDetail(@PathVariable String sessionId) {
        InterviewDetailVO detail = interviewService.getInterviewDetail(sessionId);
        return ApiResponse.success(detail);
    }

    /**
     * 删除面试会话
     * @param sessionId 面试会话ID
     * @return 删除结果
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ApiResponse<Void> deleteInterview(@PathVariable String sessionId) {
        interviewService.deleteInterview(sessionId);
        return ApiResponse.success();
    }

    /**
     * 导出面试报告PDF
     * @param sessionId 面试会话ID
     * @return PDF文件
     */
    @GetMapping("/sessions/{sessionId}/export")
    public ResponseEntity<byte[]> exportReportPdf(@PathVariable String sessionId) {
        byte[] pdfBytes = interviewService.exportReportPdf(sessionId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment",
            URLEncoder.encode("interview-report.pdf", StandardCharsets.UTF_8));

        return ResponseEntity.ok()
            .headers(headers)
            .body(pdfBytes);
    }

    /**
     * 获取用户的面试统计
     * @param userId 用户ID
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public ApiResponse<InterviewStatisticsVO> getInterviewStatistics(
        @RequestParam Long userId
    ) {
        InterviewStatisticsVO statistics = interviewService.getInterviewStatistics(userId);
        return ApiResponse.success(statistics);
    }

    /**
     * 通过问题ID获取问题评估详情
     * @param questionId 问题ID
     * @return 问题评估详情
     */
    @GetMapping("/questions/{questionId}")
    public ApiResponse<InterviewQuestionItemVO> getQuestionEvaluationDetail(@PathVariable Long questionId) {
        InterviewQuestionItemVO detail = interviewService.getQuestionEvaluationDetail(questionId);
        return ApiResponse.success(detail);
    }

    //TODO  刷新页面 用户刷新浏览器时
    //
    //前端不知道
    //
    //当前问题
    //聊天记录
}
