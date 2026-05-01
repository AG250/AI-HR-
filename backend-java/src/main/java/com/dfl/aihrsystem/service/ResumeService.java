package com.dfl.aihrsystem.service;

import com.dfl.aihrsystem.entity.InterviewResumeAnalysis;
import com.dfl.aihrsystem.vo.ResumeDetailVO;
import com.dfl.aihrsystem.vo.ResumeListItemVO;
import org.apache.tika.exception.TikaException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface ResumeService {
    /**
     * 上传简历
     *
     * @param file 简历文件
     * @param userId 用户ID
     * @return 包含简历ID和状态的响应
     */
    Map<String, Object> upload(MultipartFile file, Long userId);

    /**
     * 检查文件是否重复
     *
     * @param fileHash 文件哈希值
     * @return 是否重复
     */
    boolean isFileDuplicate(String fileHash);

    /**
     * 发送简历到 Redis Stream 进行异步分析
     *
     * @param resumeId 简历ID
     */
    void sendToRedisStream(Long resumeId);

    /**
     * 解析简历文字,将解析文字保存到数据库中
     *
     * @param resumeId 简历ID
     */
    void parseResumeTextAndAnalyze(Long resumeId) throws TikaException, IOException;

    /**
     * 获取所有简历列表
     *
     * @return 简历列表
     */
    List<ResumeListItemVO> getAllResumes();

    /**
     * 获取简历详情
     *
     * @param id 简历ID
     * @return 简历详情
     */
    ResumeDetailVO getResumeDetail(Long id);

    /**
     * 删除简历
     *
     * @param id 简历ID
     */
    void deleteResume(Long id);

    /**
     * 重新分析简历
     *
     * @param id 简历ID
     */
    void reanalyze(Long id);

    /**
     * 导出简历分析报告为PDF
     *
     * @param id 简历ID
     * @return PDF字节数组
     */
    byte[] exportAnalysisPdf(Long id);

    /**
     * 健康检查
     *
     * @return 健康状态
     */
    Map<String, String> health();
}
