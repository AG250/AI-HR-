package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewResumeAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InterviewResumeAnalysisMapper {
    /**
     * 插入一条新的简历分析结果
     *
     * @param analysis 简历分析实体
     * @return 影响行数
     */
    int insert(InterviewResumeAnalysis analysis);

    /**
     * 根据ID查询简历分析结果
     *
     * @param id 分析ID
     * @return 简历分析实体
     */
    InterviewResumeAnalysis selectById(@Param("id") Long id);

    /**
     * 根据简历ID判断是否存在分析
     * @param resumeId
     * @return
     */
    int isExistByResumeId(@Param("resumeId") Long resumeId);

    /**
     * 根据简历ID查询简历分析结果
     *
     * @param resumeId 简历ID
     * @return 简历分析实体
     */
    InterviewResumeAnalysis selectByResumeId(@Param("resumeId") Long resumeId);

    /**
     * 更新分析实体
     * @param analysis
     * @return
     */
    void update (InterviewResumeAnalysis analysis);

    void updateByResumeId(InterviewResumeAnalysis analysisDTO);

    /**
     * 根据面试会话 ID 删除简历分析
     * @param sessionId 面试会话 ID
     * @return 影响行数
     */
    int deleteBySessionId(@Param("sessionId") String sessionId);
}
