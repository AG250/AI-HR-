package com.dfl.aihrsystem.service.impl;

import com.dfl.aihrsystem.client.AIInterviewClient;
import com.dfl.aihrsystem.client.dto.*;
import com.dfl.aihrsystem.config.InterviewConfig;
import com.dfl.aihrsystem.constant.InterviewSessionStatusConstant;
import com.dfl.aihrsystem.constant.MessageConstant;
import com.dfl.aihrsystem.dto.AnswerRequest;
import com.dfl.aihrsystem.dto.StartInterviewRequest;
import com.dfl.aihrsystem.entity.*;
import com.dfl.aihrsystem.mapper.*;
import com.dfl.aihrsystem.service.InterviewService;
import com.dfl.aihrsystem.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import static com.dfl.aihrsystem.constant.InterviewSessionStatusConstant.*;

@Service
@Slf4j
public class InterviewServiceImpl implements InterviewService {

    private final AIInterviewClient aiClient;
    private final InterviewSessionMapper sessionMapper;
    private final InterviewQuestionMapper questionMapper;
    private final InterviewMessageMapper messageMapper;
    private final InterviewEvaluationMapper evaluationMapper;
    private final InterviewReportMapper reportMapper;
    private final InterviewResumeAnalysisMapper resumeAnalysisMapper;
    private final ResumeMapper resumeMapper;
    private final InterviewConfig interviewConfig;

    @Autowired
    public InterviewServiceImpl(AIInterviewClient aiClient, InterviewSessionMapper sessionMapper, InterviewQuestionMapper questionMapper, InterviewMessageMapper messageMapper, InterviewEvaluationMapper evaluationMapper, InterviewReportMapper reportMapper, InterviewResumeAnalysisMapper resumeAnalysisMapper, ResumeMapper resumeMapper, InterviewConfig interviewConfig) {
        this.aiClient = aiClient;
        this.sessionMapper = sessionMapper;
        this.questionMapper = questionMapper;
        this.messageMapper = messageMapper;
        this.evaluationMapper = evaluationMapper;
        this.reportMapper = reportMapper;
        this.resumeAnalysisMapper = resumeAnalysisMapper;
        this.resumeMapper = resumeMapper;
        this.interviewConfig = interviewConfig;
    }

    @Override
    @Transactional
    public InterviewSessionVO createInterviewSession(StartInterviewRequest request) {
        // 1. 创建并保存会话实体
        InterviewSession session = new InterviewSession();
        String sessionId = UUID.randomUUID().toString();
        session.setId(sessionId);
        session.setUserId(request.getUserId());
        session.setResumeId(request.getResumeId());
        session.setStatus(INTERVIEW_SESSION_BEGIN); // 初始状态
        session.setStartTime(LocalDateTime.now());
        session.setCreatedAt(LocalDateTime.now());
        
        //判断当前简历是否已经被分析过了
        InterviewResumeAnalysis getAnalysis = resumeAnalysisMapper.selectByResumeId(request.getResumeId());
        ResumeAnalysisResponse analysisRes = null; //简历分析结果
        Long resumeAnalysisId = null; //简历分析ID
        
        if(getAnalysis == null){
            //没有被分析过，所以这里调用python进行分析

            // 2. 获取简历文本 (此处假设通过resumeId从数据库获取)
            Resume resume = resumeMapper.selectById(request.getResumeId());
            if (resume == null || resume.getParsedText() == null) {
                throw new RuntimeException("Resume not found or not parsed for id: " + request.getResumeId());
            }


            // 3. 调用Python Agent进行简历分析
            ResumeAnalysisRequest analysisReq = new ResumeAnalysisRequest();
            analysisReq.setResumeText(resume.getParsedText());
            analysisRes = aiClient.analyzeResume(analysisReq);

            // 4. 保存简历分析结果
            InterviewResumeAnalysis analysis = new InterviewResumeAnalysis();
            analysis.setResumeId(request.getResumeId());
            try {
                ObjectMapper mapper = new ObjectMapper();
                analysis.setAnalysisJson(mapper.writeValueAsString(analysisRes));
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to serialize resume analysis response", e);
            }
            analysis.setCreatedAt(LocalDateTime.now());
            resumeAnalysisMapper.insert(analysis);
            resumeAnalysisId = analysis.getId();
        }
        else{
            log.info("简历已经分析，不需要调用LLM");
            resumeAnalysisId = getAnalysis.getId();
            //将数据库分析json转换为实体类
            try {
                ObjectMapper mapper = new ObjectMapper();
                // 将 JSON 字符串转为 Java 对象
                analysisRes = mapper.readValue(getAnalysis.getAnalysisJson(), ResumeAnalysisResponse.class);
            } catch (JsonProcessingException e) {
                    throw new RuntimeException("json转换成分析结果类失败", e);
            }
        }
        
        // 设置简历分析ID到会话
        session.setResumeAnalysisId(resumeAnalysisId);
        sessionMapper.insert(session);


        // 5. 调用Python Agent生成面试计划
        InterviewPlanRequest planReq = new InterviewPlanRequest();
        planReq.setPosition(request.getPosition());
        planReq.setDifficulty(request.getDifficulty());
        planReq.setQuestionCount(interviewConfig.getQuestionCount());
        planReq.setResumeAnalysis(analysisRes);
        InterviewPlanResponse planRes = aiClient.planInterview(planReq);

        log.debug("得到的面试计划：{}", planRes);
        // 6. 保存面试问题
        List<InterviewQuestion> questions = new ArrayList<>();
        final int[] order = {1};
        planRes.getQuestions().forEach(q -> {
            InterviewQuestion question = new InterviewQuestion();
            question.setSessionId(sessionId);
            question.setQuestionText(q.getQuestion());
            question.setQuestionType(q.getType());
            question.setKnowledgePoint(q.getKnowledge());
            question.setCreatedAt(LocalDateTime.now());
            question.setQuestionOrder(order[0]++);
            question.setIsFollowup(0); // 主问题
            questions.add(question);
        });
        questionMapper.insertBatch(questions);

        // 7. 更新会话状态和当前问题ID
        InterviewQuestion firstQuestion = questions.get(0);
        log.info("firstQuestion: {}", firstQuestion);
        session.setStatus(INTERVIEW_SESSION_PROCESSING);
        session.setCurrentQuestionId(firstQuestion.getId());
        sessionMapper.update(session);

        // 8. 写入第一题的QUESTION message
        InterviewMessage questionMessage = new InterviewMessage();
        questionMessage.setSessionId(sessionId);
        questionMessage.setQuestionId(firstQuestion.getId());
        questionMessage.setRole(MessageConstant.AI);
        questionMessage.setContent(firstQuestion.getQuestionText());
        questionMessage.setMessageType(MessageConstant.QUESTION);
        questionMessage.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(questionMessage);

        // 9. 准备并返回VO
        InterviewSessionVO sessionVO = new InterviewSessionVO();
        sessionVO.setSessionId(sessionId);
        InterviewQuestionVO questionVO = new InterviewQuestionVO();
//        BeanUtils.copyProperties(firstQuestion, questionVO);
        questionVO.setQuestionText(firstQuestion.getQuestionText());
        questionVO.setQuestionId(firstQuestion.getId());
        sessionVO.setFirstQuestion(questionVO);

        log.info(sessionVO.toString());
        return sessionVO;
    }

    @Override
    public InterviewQuestionVO getCurrentQuestion(String sessionId) {
        InterviewSession session = sessionMapper.selectById(sessionId);
        if (session == null || !INTERVIEW_SESSION_PROCESSING.equals(session.getStatus())) {
            throw new RuntimeException("Invalid session or session not in progress.");
        }

        InterviewQuestion question = questionMapper.selectById(session.getCurrentQuestionId());
        if (question == null) {
            // 可能所有问题都已回答完毕
            return null;
        }

        return toQuestionVO(question);
    }

    @Override
    @Transactional
    public AnswerResponseVO submitAnswer(String sessionId, AnswerRequest request) {
        // 1. 验证会话和问题
        InterviewSession session = sessionMapper.selectById(sessionId);
        log.info("这是查出来的会话{}", session);
        log.info("这是传过来的请求{}", request);
        if (session == null || !INTERVIEW_SESSION_PROCESSING.equals(session.getStatus())) {
            throw new RuntimeException("Invalid session or session not in progress.");
        }
        if (!session.getCurrentQuestionId().equals(request.getQuestionId())) {
            throw new RuntimeException("Submitted answer for non-current question.");
        }
        InterviewQuestion currentQuestion = questionMapper.selectById(request.getQuestionId());

        // 2. 保存用户回答消息
        InterviewMessage userAnswer = new InterviewMessage();
        userAnswer.setSessionId(sessionId);
        userAnswer.setQuestionId(request.getQuestionId());
        userAnswer.setRole(MessageConstant.USER);
        userAnswer.setContent(request.getAnswer());
        userAnswer.setCreatedAt(LocalDateTime.now());
        userAnswer.setMessageType(MessageConstant.ANSWER);
        messageMapper.insert(userAnswer);

        // 3. 调用Python Agent评估回答
        InterviewResumeAnalysis analysis = resumeAnalysisMapper.selectById(session.getResumeAnalysisId());
        ResumeAnalysisResponse resumeContext;
        try {
            ObjectMapper mapper = new ObjectMapper();
            resumeContext = mapper.readValue(analysis.getAnalysisJson(), ResumeAnalysisResponse.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize resume analysis response", e);
        }

        EvaluationRequest evalReq = new EvaluationRequest();
        evalReq.setQuestion(currentQuestion.getQuestionText());
        evalReq.setAnswer(request.getAnswer());
        evalReq.setResumeContext(resumeContext); // 传递简历上下文
        log.info("这是传过去的参数{}", evalReq);
        EvaluationResponse evalRes = aiClient.evaluateAnswer(evalReq);

        // 4. 保存评估结果
        saveEvaluation(sessionId, request, evalRes, userAnswer.getId(), currentQuestion);

        // 5. 检查是否需要生成追问
        InterviewQuestion nextQuestion;
        Long parentQuestionId = currentQuestion.getParentQuestionId() != null ? currentQuestion.getParentQuestionId() : currentQuestion.getId();
        int currentFollowupCount = questionMapper.countFollowupQuestions(parentQuestionId);
        
        if (currentFollowupCount < interviewConfig.getMaxFollowupCount()) {
            // 未达到最大追问数量，尝试生成追问
            FollowupRequest followReq = new FollowupRequest();
            followReq.setQuestion(currentQuestion.getQuestionText());
            followReq.setAnswer(request.getAnswer());
            followReq.setEvaluation(evalRes);
            FollowupResponse followupRes = aiClient.getFollowupQuestion(followReq);
            log.debug("获取到python的{}", followupRes);
            
            if (followupRes != null && followupRes.getFollowupQuestion() != null && !followupRes.getFollowupQuestion().isEmpty()) {
                // 有追问，创建并保存追问问题
                nextQuestion = createAndSaveFollowupQuestion(sessionId, followupRes.getFollowupQuestion(), parentQuestionId);
            } else {
                // 没有追问，获取下一个主问题
                nextQuestion = findNextMainQuestion(sessionId, parentQuestionId);
            }
        } else {
            // 已达到最大追问数量，获取下一个主问题
            log.info("问题{}已达到最大追问数量{}，不再生成追问", parentQuestionId, interviewConfig.getMaxFollowupCount());
            nextQuestion = findNextMainQuestion(sessionId, parentQuestionId);
            log.info("问题获取方法的参数 {},{}",sessionId, currentQuestion.getId());
            log.info("下一个问题是：{}", nextQuestion);
        }

        // 7. 更新会话的current_question_id
        if (nextQuestion != null) {
            session.setCurrentQuestionId(nextQuestion.getId());
            
            // 写入nextQuestion的QUESTION message
            InterviewMessage questionMessage = new InterviewMessage();
            questionMessage.setSessionId(sessionId);
            questionMessage.setQuestionId(nextQuestion.getId());
            questionMessage.setRole(MessageConstant.AI);
            questionMessage.setContent(nextQuestion.getQuestionText());
            questionMessage.setMessageType(MessageConstant.QUESTION);
            questionMessage.setCreatedAt(LocalDateTime.now());
            messageMapper.insert(questionMessage);
        } else {
            // 所有问题已结束
            session.setCurrentQuestionId(null);
            session.setStatus(INTERVIEW_SESSION_END); // 等待生成报告
        }
        sessionMapper.update(session);

        // 8. 构造并返回VO
        AnswerResponseVO responseVO = new AnswerResponseVO();
        responseVO.setEvaluation(evalRes);
        responseVO.setNextQuestion(toQuestionVO(nextQuestion));
        return responseVO;
    }

    @Override
    @Transactional
    public InterviewReportVO generateReport(String sessionId) throws JsonProcessingException {
        // 1. 验证会话
        InterviewSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new RuntimeException("Session not found.");
        }

        // 2. 调用Python Agent生成总结
        SummaryRequest summaryReq = new SummaryRequest();
        summaryReq.setHistory(messageMapper.selectBySessionId(sessionId));
        summaryReq.setEvaluations(evaluationMapper.selectBySessionId(sessionId));
        SummaryResponse summaryRes = aiClient.getSummary(summaryReq);


        // 3. 保存报告
        InterviewReport report = new InterviewReport();
        report.setSessionId(sessionId);
//        BeanUtils.copyProperties(summaryRes, report);

        ObjectMapper mapper = new ObjectMapper();
        report.setSummary(summaryRes.getSummary());
        report.setStrengths(mapper.writeValueAsString(summaryRes.getStrengths()));
        report.setWeaknesses(mapper.writeValueAsString(summaryRes.getWeaknesses()));
        report.setSuggestions(mapper.writeValueAsString(summaryRes.getSuggestions()));
        System.out.println("report:" + report);
        report.setCreatedAt(LocalDateTime.now());
        // report.setReportFileUrl(...); // PDF生成逻辑
        reportMapper.insert(report);

        // 4. 更新会话状态
        session.setStatus(INTERVIEW_SESSION_END);
        session.setEndTime(LocalDateTime.now());
        sessionMapper.update(session);

        // 5. 构造并返回VO
        InterviewReportVO reportVO = new InterviewReportVO();
        BeanUtils.copyProperties(report, reportVO);
        return reportVO;
    }

    // --- 辅助方法 ---

    private InterviewQuestionVO toQuestionVO(InterviewQuestion question) {
        if (question == null) {
            return null;
        }
        InterviewQuestionVO vo = new InterviewQuestionVO();
        vo.setQuestionId(question.getId());
        vo.setQuestionText(question.getQuestionText());
        return vo;
    }

    private void saveEvaluation(String sessionId, AnswerRequest request, EvaluationResponse evalRes, Long messageId, InterviewQuestion question) {
        InterviewEvaluation evaluation = new InterviewEvaluation();
        evaluation.setSessionId(sessionId);
        evaluation.setQuestionId(request.getQuestionId());
        evaluation.setQuestion(question.getQuestionText());
        evaluation.setAnswer(request.getAnswer());
        evaluation.setScore(evalRes.getTotalScore());
        evaluation.setFeedback(evalRes.getFeedback());
        evaluation.setCreatedAt(LocalDateTime.now());
        evaluation.setMessageId(messageId);

        if (evalRes.getDimensions() != null) {
            evaluation.setProjectExperience(evalRes.getDimensions().get("project_experience"));
            evaluation.setSkillMatch(evalRes.getDimensions().get("skill_match"));
            evaluation.setContentCompleteness(evalRes.getDimensions().get("content_completeness"));
            evaluation.setStructureClarity(evalRes.getDimensions().get("structure_clarity"));
            evaluation.setExpressionProfessional(evalRes.getDimensions().get("expression_professional"));
        }

        evaluationMapper.insert(evaluation);

        // 保存EVALUATION类型的message
        InterviewMessage evaluationMessage = new InterviewMessage();
        evaluationMessage.setSessionId(sessionId);
        evaluationMessage.setQuestionId(request.getQuestionId());
        evaluationMessage.setRole(MessageConstant.AI);
        evaluationMessage.setContent("");
        evaluationMessage.setMessageType(MessageConstant.EVALUATION);
        evaluationMessage.setCreatedAt(LocalDateTime.now());
        try {
            ObjectMapper mapper = new ObjectMapper();
            evaluationMessage.setExtraData(mapper.writeValueAsString(evalRes));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize evaluation response", e);
        }
        messageMapper.insert(evaluationMessage);
    }

    private InterviewQuestion createAndSaveFollowupQuestion(String sessionId, String questionText, Long parentQuestionId) {
        InterviewQuestion followup = new InterviewQuestion();
        followup.setSessionId(sessionId);
        followup.setQuestionText(questionText);
        followup.setParentQuestionId(parentQuestionId);
        followup.setIsFollowup(1);
        followup.setCreatedAt(LocalDateTime.now());
        // 追问没有固定顺序，order可以为null
        questionMapper.insert(followup); // 使用单个插入，确保ID回填
        return followup;
    }

    private InterviewQuestion findNextMainQuestion(String sessionId, Long currentId) {
        return questionMapper.selectNextMainQuestion(sessionId, currentId);
    }

    @Override
    public InterviewDetailsVO getInterviewDetails(String sessionId) {
        log.debug("面试详情的sessionID:{}", sessionId);
        InterviewDetailsVO detailsVO = new InterviewDetailsVO();
        detailsVO.setMessages(messageMapper.selectBySessionId(sessionId));
        return detailsVO;
    }

    @Override
    public List<InterviewListItemVO> getInterviewList(Long userId, String status, Long resumeId) {
        try {
            return sessionMapper.selectInterviewList(userId, status, resumeId);
        } catch (Exception e) {
            log.error("Failed to get interview list", e);
            throw new RuntimeException("获取面试列表失败");
        }
    }

    @Override
    public InterviewDetailVO getInterviewDetail(String sessionId) {
        try {
            InterviewSession session = sessionMapper.selectById(sessionId);
            if (session == null) {
                throw new RuntimeException("面试会话不存在");
            }

            InterviewDetailVO detailVO = new InterviewDetailVO();
            detailVO.setSessionId(session.getId());
            detailVO.setResumeId(session.getResumeId());
            detailVO.setStatus(session.getStatus());
            detailVO.setStartTime(session.getStartTime());
            detailVO.setEndTime(session.getEndTime());
            detailVO.setCreatedAt(session.getCreatedAt());

            if (session.getResumeId() != null) {
                Resume resume = resumeMapper.selectById(session.getResumeId());
                if (resume != null) {
                    detailVO.setResumeName(resume.getFileName());
                    detailVO.setResumeFileUrl(resume.getFileUrl());
                }
            }

            List<InterviewQuestion> questions = questionMapper.selectBySessionId(sessionId);
            detailVO.setQuestionCount(questions.size());

            List<InterviewMessage> messages = messageMapper.selectBySessionId(sessionId);
            long answerCount = messages.stream().filter(m -> "USER".equals(m.getRole())).count();
            detailVO.setAnswerCount((int) answerCount);

            List<InterviewEvaluation> evaluations = evaluationMapper.selectBySessionId(sessionId);
            if (!evaluations.isEmpty()) {
                double avgScore = evaluations.stream()
                    .mapToInt(InterviewEvaluation::getScore)
                    .average()
                    .orElse(0.0);
                detailVO.setAverageScore(avgScore);
            }

            List<InterviewQuestionItemVO> questionItems = new ArrayList<>();
            for (InterviewQuestion question : questions) {
                InterviewQuestionItemVO itemVO = new InterviewQuestionItemVO();
                itemVO.setQuestionId(question.getId());
                itemVO.setQuestionText(question.getQuestionText());
                itemVO.setQuestionType(question.getQuestionType());
                itemVO.setKnowledgePoint(question.getKnowledgePoint());
                itemVO.setQuestionOrder(question.getQuestionOrder());
                itemVO.setIsFollowup(question.getIsFollowup() == 1);
                itemVO.setParentQuestionId(question.getParentQuestionId());
                itemVO.setCreatedAt(question.getCreatedAt());

                InterviewEvaluation evaluation = evaluations.stream()
                    .filter(e -> question.getId().equals(e.getQuestionId()))
                    .findFirst()
                    .orElse(null);
                if (evaluation != null) {
                    itemVO.setAnswer(evaluation.getAnswer());
                    itemVO.setScore(evaluation.getScore());
                    itemVO.setFeedback(evaluation.getFeedback());
                }

                questionItems.add(itemVO);
            }
            detailVO.setQuestions(questionItems);

            List<InterviewMessageVO> messageVOs = new ArrayList<>();
            for (InterviewMessage message : messages) {
                InterviewMessageVO messageVO = new InterviewMessageVO();
                messageVO.setId(message.getId());
                messageVO.setSessionId(message.getSessionId());
                messageVO.setQuestionId(message.getQuestionId());
                messageVO.setRole(message.getRole());
                messageVO.setContent(message.getContent());
                messageVO.setMessageType(message.getMessageType());
                messageVO.setCreatedAt(message.getCreatedAt());
                messageVOs.add(messageVO);
            }
            detailVO.setMessages(messageVOs);

            InterviewScoreSummaryVO scoreSummary = new InterviewScoreSummaryVO();
            if (!evaluations.isEmpty()) {
                double avgScore = evaluations.stream()
                    .mapToInt(InterviewEvaluation::getScore)
                    .average()
                    .orElse(0.0);
                int totalScore = evaluations.stream()
                    .mapToInt(InterviewEvaluation::getScore)
                    .sum();
                scoreSummary.setAverageScore(avgScore);
                scoreSummary.setTotalScore(totalScore);
                scoreSummary.setEvaluationCount(evaluations.size());

                double avgProjectExperience = evaluations.stream()
                    .mapToInt(e -> e.getProjectExperience() != null ? e.getProjectExperience() : 0)
                    .average()
                    .orElse(0.0);
                double avgSkillMatch = evaluations.stream()
                    .mapToInt(e -> e.getSkillMatch() != null ? e.getSkillMatch() : 0)
                    .average()
                    .orElse(0.0);
                double avgContentCompleteness = evaluations.stream()
                    .mapToInt(e -> e.getContentCompleteness() != null ? e.getContentCompleteness() : 0)
                    .average()
                    .orElse(0.0);
                double avgStructureClarity = evaluations.stream()
                    .mapToInt(e -> e.getStructureClarity() != null ? e.getStructureClarity() : 0)
                    .average()
                    .orElse(0.0);
                double avgExpressionProfessional = evaluations.stream()
                    .mapToInt(e -> e.getExpressionProfessional() != null ? e.getExpressionProfessional() : 0)
                    .average()
                    .orElse(0.0);

                scoreSummary.setAvgProjectExperience(avgProjectExperience);
                scoreSummary.setAvgSkillMatch(avgSkillMatch);
                scoreSummary.setAvgContentCompleteness(avgContentCompleteness);
                scoreSummary.setAvgStructureClarity(avgStructureClarity);
                scoreSummary.setAvgExpressionProfessional(avgExpressionProfessional);
            }
            detailVO.setScoreSummary(scoreSummary);

            InterviewReport report = reportMapper.selectBySessionId(sessionId);
            if (report != null) {

                InterviewReportVO reportVO = new InterviewReportVO();
                reportVO.setSummary(report.getSummary());
                reportVO.setStrengths(report.getStrengths());
                reportVO.setWeaknesses(report.getWeaknesses());
                reportVO.setSuggestions(report.getSuggestions());
                reportVO.setReportFileUrl(report.getReportFileUrl());
                detailVO.setReport(reportVO);
            }

            return detailVO;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to get interview detail: {}", sessionId, e);
            throw new RuntimeException("获取面试详情失败");
        }
    }

    @Override
    @Transactional
    public void deleteInterview(String sessionId) {
        try {
            // 1. 先获取面试会话信息，获取 resume_analysis_id
            InterviewSession session = sessionMapper.selectById(sessionId);
//            if (session != null && session.getResumeAnalysisId() != null) {
//                // 2. 删除简历分析记录
//                resumeAnalysisMapper.deleteBySessionId(sessionId);
//            }
            
            // 3. 删除相关的子表记录（级联删除）
            reportMapper.deleteBySessionId(sessionId);
            evaluationMapper.deleteBySessionId(sessionId);
            messageMapper.deleteBySessionId(sessionId);
            questionMapper.deleteBySessionId(sessionId);
            
            // 4. 最后删除面试会话
            sessionMapper.deleteById(sessionId);
        } catch (Exception e) {
            log.error("Failed to delete interview: {}", sessionId, e);
            throw new RuntimeException("删除面试会话失败");
        }
    }

    @Override
    public byte[] exportReportPdf(String sessionId) {
        try {
            InterviewDetailVO detail = getInterviewDetail(sessionId);
            
            InterviewReport report = reportMapper.selectBySessionId(sessionId);
            if (report == null) {
                throw new RuntimeException("面试报告不存在，请先生成报告");
            }

            return new byte[0];
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to export interview report PDF: {}", sessionId, e);
            throw new RuntimeException("导出面试报告失败");
        }
    }

    @Override
    public InterviewStatisticsVO getInterviewStatistics(Long userId) {
        try {
            InterviewStatisticsVO statistics = sessionMapper.selectInterviewStatistics(userId);
            if (statistics == null) {
                statistics = new InterviewStatisticsVO();
                statistics.setTotalInterviews(0);
                statistics.setCompletedInterviews(0);
                statistics.setInProgressInterviews(0);
                statistics.setCreatedInterviews(0);
                statistics.setTotalQuestions(0);
                statistics.setTotalAnswers(0);
                statistics.setAverageScore(0.0);
                statistics.setHighestScore(0.0);
                statistics.setLowestScore(0.0);
            }
            return statistics;
        } catch (Exception e) {
            log.error("Failed to get interview statistics for user: {}", userId, e);
            throw new RuntimeException("获取面试统计失败");
        }
    }

    @Override
    public InterviewQuestionItemVO getQuestionEvaluationDetail(Long questionId) {
        try {
            // 1. 获取问题信息
            InterviewQuestion question = questionMapper.selectById(questionId);
            if (question == null) {
                throw new RuntimeException("问题不存在");
            }

            // 2. 获取评估信息
            InterviewEvaluation evaluation = evaluationMapper.selectByQuestionId(questionId);

            // 3. 构造返回VO
            InterviewQuestionItemVO itemVO = new InterviewQuestionItemVO();
            itemVO.setQuestionId(question.getId());
            itemVO.setQuestionText(question.getQuestionText());
            itemVO.setQuestionType(question.getQuestionType());
            itemVO.setKnowledgePoint(question.getKnowledgePoint());
            itemVO.setQuestionOrder(question.getQuestionOrder());
            itemVO.setIsFollowup(question.getIsFollowup() == 1);
            itemVO.setParentQuestionId(question.getParentQuestionId());
            itemVO.setCreatedAt(question.getCreatedAt());

            if (evaluation != null) {
                itemVO.setAnswer(evaluation.getAnswer());
                itemVO.setScore(evaluation.getScore());
                itemVO.setFeedback(evaluation.getFeedback());
                
                // 构造维度评分
                Map<String, Integer> dimensions = new HashMap<>();
                if (evaluation.getProjectExperience() != null) {
                    dimensions.put("project_experience", evaluation.getProjectExperience());
                }
                if (evaluation.getSkillMatch() != null) {
                    dimensions.put("skill_match", evaluation.getSkillMatch());
                }
                if (evaluation.getContentCompleteness() != null) {
                    dimensions.put("content_completeness", evaluation.getContentCompleteness());
                }
                if (evaluation.getStructureClarity() != null) {
                    dimensions.put("structure_clarity", evaluation.getStructureClarity());
                }
                if (evaluation.getExpressionProfessional() != null) {
                    dimensions.put("expression_professional", evaluation.getExpressionProfessional());
                }
                itemVO.setDimensions(dimensions);
            }

            return itemVO;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to get question evaluation detail: {}", questionId, e);
            throw new RuntimeException("获取问题评估详情失败");
        }
    }
}
