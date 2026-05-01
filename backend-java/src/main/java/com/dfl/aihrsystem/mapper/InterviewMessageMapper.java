package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InterviewMessageMapper {
    /**
     * 插入一条新的面试消息（问题或回答）
     *
     * @param message 消息实体
     * @return 影响行数
     */
    int insert(InterviewMessage message);

    /**
     * 根据会话ID查询消息列表
     *
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<InterviewMessage> selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据会话ID删除消息
     *
     * @param sessionId 会话ID
     * @return 影响行数
     */
    int deleteBySessionId(@Param("sessionId") String sessionId);

}
