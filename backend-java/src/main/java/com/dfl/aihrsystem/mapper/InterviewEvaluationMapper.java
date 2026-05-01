package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewEvaluation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InterviewEvaluationMapper {
    /**
     * 插入一条新的面试评估记录
     *
     * @param evaluation 评估实体
     * @return 影响行数
     */
    int insert(InterviewEvaluation evaluation);

    /**
     * 根据会话ID查询评估列表
     *
     * @param sessionId 会话ID
     * @return 评估列表
     */
    List<InterviewEvaluation> selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据会话ID删除评估记录
     *
     * @param sessionId 会话ID
     * @return 影响行数
     */
    int deleteBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据问题ID查询评估记录
     *
     * @param questionId 问题ID
     * @return 评估记录
     */
    InterviewEvaluation selectByQuestionId(@Param("questionId") Long questionId);

}
