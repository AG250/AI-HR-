package com.dfl.aihrsystem.service.impl;

import com.dfl.aihrsystem.client.AIInterviewClient;
import com.dfl.aihrsystem.client.dto.ResumeAnalysisRequest;
import com.dfl.aihrsystem.client.dto.ResumeAnalysisResponse;
import com.dfl.aihrsystem.constant.ResumeConstant;
import com.dfl.aihrsystem.entity.InterviewResumeAnalysis;
import com.dfl.aihrsystem.entity.Resume;
import com.dfl.aihrsystem.exception.ResumeException;
import com.dfl.aihrsystem.mapper.InterviewResumeAnalysisMapper;
import com.dfl.aihrsystem.mapper.ResumeAnalysisMapper;
import com.dfl.aihrsystem.mapper.ResumeMapper;
import com.dfl.aihrsystem.service.ResumeService;
import com.dfl.aihrsystem.utils.FileUtil;
import com.dfl.aihrsystem.vo.ResumeAnalysisHistoryVO;
import com.dfl.aihrsystem.vo.ResumeDetailVO;
import com.dfl.aihrsystem.vo.ResumeListItemVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.tika.exception.TikaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ResumeServiceImpl implements ResumeService {

    private static final Logger logger = LoggerFactory.getLogger(ResumeServiceImpl.class);

    private final ResumeMapper resumeMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final AIInterviewClient aiClient;
    private final InterviewResumeAnalysisMapper resumeAnalysisMapper;
    private final ResumeAnalysisMapper analysisMapper;
    private final ObjectMapper objectMapper;

    @Autowired
    public ResumeServiceImpl(ResumeMapper resumeMapper, StringRedisTemplate stringRedisTemplate, AIInterviewClient aiClient, InterviewResumeAnalysisMapper resumeAnalysisMapper, ResumeAnalysisMapper analysisMapper) {
        this.resumeMapper = resumeMapper;
        this.stringRedisTemplate = stringRedisTemplate;
        this.aiClient = aiClient;
        this.resumeAnalysisMapper = resumeAnalysisMapper;
        this.analysisMapper = analysisMapper;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> upload(MultipartFile file, Long userId) {
        try {
            // 1. 接收文件
            if (file.isEmpty()) {
                throw new ResumeException(ResumeConstant.FILE_UPLOAD_FAILED);
            }

            // 2. 计算 hash
            String fileHash = FileUtil.calculateFileHash(file);

            // 3. 检查是否重复（优化为秒传）
            Resume existingResume = resumeMapper.selectByFileHashAndStatus(fileHash, ResumeConstant.RESUME_STATUS_COMPLETED);
            if (existingResume != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("resumeId", existingResume.getId());
                response.put("status", existingResume.getStatus());
                response.put("message", "检测到重复文件，已复用解析结果");
                return response;
            }

            // 4. 存储文件
            String originalFileName = file.getOriginalFilename();
            if(originalFileName == null){
                throw new ResumeException(ResumeConstant.FILE_UPLOAD_FAILED);
            }
            String fileName = FileUtil.generateUniqueFileName(originalFileName);
            String storagePath = System.getProperty("user.dir") + "/" + ResumeConstant.RESUME_STORAGE_PATH;
            String relativePath = ResumeConstant.RESUME_STORAGE_PATH + "/" + fileName;
            String filePath = FileUtil.storeFile(file, fileName, storagePath);

            // 5. 保存数据库（不再同步解析文本）
            Resume resume = new Resume();
            resume.setUserId(userId);
            resume.setFileName(originalFileName);
            resume.setFileUrl(relativePath); // 存储相对路径
            resume.setFileHash(fileHash);
            resume.setParsedText(null); // 等待异步解析
            resume.setStatus(ResumeConstant.RESUME_STATUS_PENDING); // 初始状态为 PENDING
            resume.setRetryCount(0); // 初始重试次数为 0
            resume.setCreatedAt(LocalDateTime.now());

            resumeMapper.insert(resume);

            // 6. 发送 Redis Stream
            sendToRedisStream(resume.getId());

            // 7. 返回成功响应参数
            Map<String, Object> response = new HashMap<>();
            response.put("resumeId", resume.getId());
            response.put("status", resume.getStatus());
            response.put("message", ResumeConstant.FILE_UPLOAD_SUCCESS);

            return response;
        } catch (Exception e) {
            logger.error("Resume upload failed", e);
            throw new ResumeException(e.getMessage());
        }
    }

    @Override
    public boolean isFileDuplicate(String fileHash) {
        return resumeMapper.countByFileHash(fileHash) > 0;
    }

    @Override
    public void sendToRedisStream(Long resumeId) {
        try {
            Map<String, String> data = new HashMap<>();
            data.put("resumeId", resumeId.toString());
            data.put("timestamp", String.valueOf(System.currentTimeMillis()));

            stringRedisTemplate.opsForStream().add(ResumeConstant.RESUME_STREAM_KEY, data);
        } catch (Exception e) {
            logger.error("Failed to send resume to Redis Stream", e);
            throw new ResumeException(ResumeConstant.REDIS_STREAM_SEND_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void parseResumeTextAndAnalyze(Long resumeId) throws TikaException, IOException {
        try {
            // 1. 查询数据库
            Resume resume = resumeMapper.selectById(resumeId);
            if (resume == null) {
                logger.warn("Resume not found: {}", resumeId);
                return;
            }

            // 2. 更新状态为 PROCESSING
            resume.setStatus(ResumeConstant.RESUME_STATUS_PROCESSING);
            resumeMapper.update(resume);

            // 3. 读取文件路径
            String fileUrl = resume.getFileUrl();
            String filePath = System.getProperty("user.dir") + "/" + fileUrl;

            // 4. 解析简历文本
            String parsedText = FileUtil.parseResume(filePath);

            //5.调用agent分析简历
            this.analyze(resumeId, parsedText);
            // 5. 更新数据库
            resume.setParsedText(parsedText);
            resume.setStatus(ResumeConstant.RESUME_STATUS_COMPLETED);
            resumeMapper.update(resume);

            logger.info("Resume analysis completed successfully: {}", resumeId);
        } catch (Exception e) {
            logger.error("Resume analysis failed: {}", resumeId, e);
            
            // 处理失败情况
            handleParseTextAndAnalyzeFailure(resumeId);
            throw e;   // 继续抛出
        }
    }

    public void analyze(Long resumeId, String parsedText) {

        // 3. 调用Python Agent进行简历分析
        ResumeAnalysisRequest analysisReq = new ResumeAnalysisRequest();
        analysisReq.setResumeText(parsedText);
        ResumeAnalysisResponse analysisRes = aiClient.analyzeResume(analysisReq);

        // 4. 保存简历分析结果
        InterviewResumeAnalysis analysis = new InterviewResumeAnalysis();
        //由于是手动分析，没有创建session.所以暂时不传递sessionId
//        analysis.setSessionId(sessionId);
        analysis.setResumeId(resumeId);
        try {
            ObjectMapper mapper = new ObjectMapper();
            analysis.setAnalysisJson(mapper.writeValueAsString(analysisRes));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize resume analysis response", e);
        }
        analysis.setCreatedAt(LocalDateTime.now());
        resumeAnalysisMapper.insert(analysis);
    }

    private void handleParseTextAndAnalyzeFailure(Long resumeId) {
        try {
            Resume resume = resumeMapper.selectById(resumeId);
            if (resume == null) {
                return;
            }

            // 增加重试次数
            int retryCount = resume.getRetryCount() + 1;
            resume.setRetryCount(retryCount);

            if (retryCount < ResumeConstant.MAX_RETRY_COUNT) {
                // 重新发送到 Redis Stream
                sendToRedisStream(resumeId);
                logger.info("Resume analysis failed, retrying ({}/{}): {}", 
                    retryCount, ResumeConstant.MAX_RETRY_COUNT, resumeId);
            } else {
                // 达到最大重试次数，标记为失败
                resume.setStatus(ResumeConstant.RESUME_STATUS_FAILED);
                logger.error("Resume analysis failed after max retries: {}", resumeId);
            }

            resumeMapper.update(resume);
        } catch (Exception ex) {
            logger.error("Failed to handle analysis failure: {}", resumeId, ex);
        }
    }

    @Override
    public List<ResumeListItemVO> getAllResumes() {
        try {
            return resumeMapper.selectResumeList();
        } catch (Exception e) {
            logger.error("Failed to get all resumes", e);
            throw new ResumeException("获取简历列表失败");
        }
    }

    @Override
    public ResumeDetailVO getResumeDetail(Long id) {
        try {
            // 1. 查询简历信息
            Resume resume = resumeMapper.selectById(id);
            if (resume == null) {
                throw new ResumeException("简历不存在");
            }

            // 2. 查询分析历史
            List<InterviewResumeAnalysis> analysisList = analysisMapper.selectByResumeId(id);

            // 3. 转换为 VO
            ResumeDetailVO detailVO = new ResumeDetailVO();
            detailVO.setId(resume.getId());
            detailVO.setFileName(resume.getFileName());
            detailVO.setFileUrl(resume.getFileUrl());
            detailVO.setStatus(resume.getStatus());
            detailVO.setRetryCount(resume.getRetryCount());
            detailVO.setErrorMessage(resume.getErrorMessage());
            detailVO.setCreatedAt(resume.getCreatedAt());

            // 4. 设置解析文本预览（前1000字符）
            if (resume.getParsedText() != null) {
                String preview = resume.getParsedText().length() > 1000 
                    ? resume.getParsedText().substring(0, 1000) 
                    : resume.getParsedText();
                detailVO.setParsedText(preview);
            }

            // 5. 设置分析历史
            List<ResumeAnalysisHistoryVO> historyList = new ArrayList<>();
            for (InterviewResumeAnalysis analysis : analysisList) {
                ResumeAnalysisHistoryVO historyVO = new ResumeAnalysisHistoryVO();
                historyVO.setId(analysis.getId());
                historyVO.setCreatedAt(analysis.getCreatedAt());

                // 解析 JSON 为对象
                if (analysis.getAnalysisJson() != null) {
                    try {
                        ResumeAnalysisResponse response = objectMapper.readValue(
                            analysis.getAnalysisJson(), 
                            ResumeAnalysisResponse.class
                        );
                        historyVO.setAnalysis(response);
                    } catch (JsonProcessingException e) {
                        logger.error("Failed to parse analysis JSON for analysis id: {}", analysis.getId(), e);
                    }
                }

                historyList.add(historyVO);
            }

            detailVO.setAnalysisHistory(historyList);

            // 6. 设置最新分析结果（第一条）
            if (!historyList.isEmpty()) {
                detailVO.setLatestAnalysis(historyList.get(0).getAnalysis());
            }

            return detailVO;
        } catch (ResumeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to get resume detail: {}", id, e);
            throw new ResumeException("获取简历详情失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteResume(Long id) {
        try {
            // 1. 删除分析记录
            analysisMapper.deleteByResumeId(id);

            // 2. 删除简历记录
            int rows = resumeMapper.deleteById(id);
            if (rows == 0) {
                throw new ResumeException("简历不存在");
            }

            logger.info("Resume deleted successfully: {}", id);
        } catch (ResumeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to delete resume: {}", id, e);
            throw new ResumeException("删除简历失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reanalyze(Long id) {
        try {
            // 1. 查询简历
            Resume resume = resumeMapper.selectById(id);
            if (resume == null) {
                throw new ResumeException("简历不存在");
            }

            // 2. 更新状态为 PENDING
            resume.setStatus(ResumeConstant.RESUME_STATUS_PENDING);
            
            // 3. 增加重试次数
            int retryCount = resume.getRetryCount() + 1;
            resume.setRetryCount(retryCount);
            
            resumeMapper.update(resume);

            // 4. 发送 Redis Stream 消息
            Map<String, String> data = new HashMap<>();
            data.put("resumeId", id.toString());
            data.put("timestamp", String.valueOf(System.currentTimeMillis()));
            stringRedisTemplate.opsForStream().add("resume_analysis_stream", data);

            logger.info("Resume reanalysis initiated: {}", id);
        } catch (ResumeException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to reanalyze resume: {}", id, e);
            throw new ResumeException("重新分析简历失败");
        }
    }

    @Override
    public byte[] exportAnalysisPdf(Long id) {
        try {
            // 1. 获取简历详情
            ResumeDetailVO detail = getResumeDetail(id);

            // 2. 创建 PDF 文档
            Document document = new Document();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, outputStream);

            document.open();

            // 3. 添加标题
            document.add(new Paragraph("简历分析报告"));
            document.add(new Paragraph("========================================"));
            document.add(new Paragraph(""));

            // 4. 添加基本信息
            document.add(new Paragraph("基本信息"));
            document.add(new Paragraph("----------------------------------------"));
            document.add(new Paragraph("文件名: " + detail.getFileName()));
            document.add(new Paragraph("状态: " + detail.getStatus()));
            document.add(new Paragraph("创建时间: " + detail.getCreatedAt()));
            document.add(new Paragraph(""));

            // 5. 添加分析结果
            if (detail.getLatestAnalysis() != null) {
                ResumeAnalysisResponse analysis = detail.getLatestAnalysis();

                document.add(new Paragraph("技能"));
                document.add(new Paragraph("----------------------------------------"));
                if (analysis.getSkills() != null) {
                    for (String skill : analysis.getSkills()) {
                        document.add(new Paragraph("- " + skill));
                    }
                }
                document.add(new Paragraph(""));

                document.add(new Paragraph("优势"));
                document.add(new Paragraph("----------------------------------------"));
                if (analysis.getStrengths() != null) {
                    for (String strength : analysis.getStrengths()) {
                        document.add(new Paragraph("- " + strength));
                    }
                }
                document.add(new Paragraph(""));

                document.add(new Paragraph("劣势"));
                document.add(new Paragraph("----------------------------------------"));
                if (analysis.getWeaknesses() != null) {
                    for (String weakness : analysis.getWeaknesses()) {
                        document.add(new Paragraph("- " + weakness));
                    }
                }
                document.add(new Paragraph(""));
            }

            document.close();

            return outputStream.toByteArray();
        } catch (DocumentException e) {
            logger.error("Failed to generate PDF for resume: {}", id, e);
            throw new ResumeException("生成PDF报告失败");
        }
    }

    @Override
    public Map<String, String> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "ok");
        return status;
    }

}