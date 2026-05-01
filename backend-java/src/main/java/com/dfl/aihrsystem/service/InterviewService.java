package com.dfl.aihrsystem.service;

import com.dfl.aihrsystem.dto.AnswerRequest;
import com.dfl.aihrsystem.dto.StartInterviewRequest;
import com.dfl.aihrsystem.vo.*;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface InterviewService {

    /**
     * 创建一个新的面试会话
     *
     * @param request 包含用户ID、简历ID等信息
     * @return 创建的会话信息，包含会话ID和第一个问题
     */
    InterviewSessionVO createInterviewSession(StartInterviewRequest request);

    /**
     * 获取当前面试问题
     *
     * @param sessionId 会话ID
     * @return 当前问题
     */
    InterviewQuestionVO getCurrentQuestion(String sessionId);

    /**
     * 提交答案并获取评估和下一个问题
     *
     * @param sessionId 会话ID
     * @param request   包含问题ID和答案
     * @return 包含评估结果和追问（或下一个主问题）
     */
    AnswerResponseVO submitAnswer(String sessionId, AnswerRequest request);

    /**
     * 结束面试并生成报告
     *
     * @param sessionId 会话ID
     * @return 面试报告
     */
    InterviewReportVO generateReport(String sessionId) throws JsonProcessingException;

    /**
     * 获取面试详情，包括所有问题、消息和评估
     *
     * @param sessionId 会话ID
     * @return 面试详情
     */
    InterviewDetailsVO getInterviewDetails(String sessionId);

    /**
     * 获取面试列表
     *
     * @param userId    用户ID（可选）
     * @param status    面试状态（可选）
     * @param resumeId  简历ID（可选）
     * @return 面试列表
     */
    List<InterviewListItemVO> getInterviewList(Long userId, String status, Long resumeId);

    /**
     * 获取面试详情（包含完整信息）
     *
     * @param sessionId 面试会话ID
     * @return 面试详情
     */
    InterviewDetailVO getInterviewDetail(String sessionId);

    /**
     * 删除面试会话
     *
     * @param sessionId 面试会话ID
     */
    void deleteInterview(String sessionId);

    /**
     * 导出面试报告PDF
     *
     * @param sessionId 面试会话ID
     * @return PDF字节数组
     */
    byte[] exportReportPdf(String sessionId);

    /**
     * 获取用户的面试统计
     *
     * @param userId 用户ID
     * @return 统计信息
     */
    InterviewStatisticsVO getInterviewStatistics(Long userId);

    /**
     * 通过问题ID获取问题评估详情
     *
     * @param questionId 问题ID
     * @return 问题评估详情
     */
    InterviewQuestionItemVO getQuestionEvaluationDetail(Long questionId);

}
