package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewResumeAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ResumeAnalysisMapper {

    /**
     * 根据简历ID查询分析历史
     * @param resumeId 简历ID
     * @return 分析历史列表
     */
    List<InterviewResumeAnalysis> selectByResumeId(@Param("resumeId") Long resumeId);

    /**
     * 根据简历ID删除分析记录
     * @param resumeId 简历ID
     * @return 影响行数
     */
    int deleteByResumeId(@Param("resumeId") Long resumeId);
}
