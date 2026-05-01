package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewSession;
import com.dfl.aihrsystem.vo.InterviewListItemVO;
import com.dfl.aihrsystem.vo.InterviewStatisticsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InterviewSessionMapper {
    /**
     * 插入一个新的面试会话
     *
     * @param session 面试会话实体
     * @return 影响行数
     */
    int insert(InterviewSession session);

    /**
     * 根据ID查询面试会话
     *
     * @param id 会话ID
     * @return 面试会话实体
     */
    InterviewSession selectById(@Param("id") String id);

    /**
     * 更新面试会话
     *
     * @param session 面试会话实体
     * @return 影响行数
     */
    int update(InterviewSession session);

    /**
     * 获取面试列表
     *
     * @param userId   用户ID（可选）
     * @param status   面试状态（可选）
     * @param resumeId 简历ID（可选）
     * @return 面试列表
     */
    List<InterviewListItemVO> selectInterviewList(@Param("userId") Long userId, @Param("status") String status, @Param("resumeId") Long resumeId);

    /**
     * 删除面试会话
     *
     * @param sessionId 会话ID
     * @return 影响行数
     */
    int deleteById(@Param("sessionId") String sessionId);

    /**
     * 获取用户面试统计
     *
     * @param userId 用户ID
     * @return 统计信息
     */
    InterviewStatisticsVO selectInterviewStatistics(@Param("userId") Long userId);

}
