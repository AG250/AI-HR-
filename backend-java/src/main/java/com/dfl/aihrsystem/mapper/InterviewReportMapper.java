package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface InterviewReportMapper {
    /**
     * 插入一条新的面试报告
     * @param report 报告实体
     * @return 影响行数
     */
    int insert(InterviewReport report);

    /**
     * 根据会话ID查询报告
     * @param sessionId 会话ID
     * @return 报告实体
     */
    InterviewReport selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据会话ID删除报告
     * @param sessionId 会话ID
     * @return 影响行数
     */
    int deleteBySessionId(@Param("sessionId") String sessionId);
}
