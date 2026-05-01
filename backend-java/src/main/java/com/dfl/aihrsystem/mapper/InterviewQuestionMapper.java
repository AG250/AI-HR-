package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.InterviewQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InterviewQuestionMapper {

    /**
     * 批量插入问题
     *
     * @param questions 问题列表
     * @return 影响行数
     */
    int insertBatch(@Param("questions") List<InterviewQuestion> questions);

    /**
     * 插入单个问题
     *
     * @param question 问题实体
     * @return 影响行数
     */
    int insert(InterviewQuestion question);

    /**
     * 根据会话ID查询问题列表，按问题顺序排序
     *
     * @param sessionId 会话ID
     * @return 问题列表
     */
    List<InterviewQuestion> selectBySessionId(@Param("sessionId") String sessionId);

    /**
     * 根据ID查询问题
     *
     * @param id 问题ID
     * @return 问题实体
     */
    InterviewQuestion selectById(@Param("id") Long id);

    /**
     * 查询下一个主问题
     *
     * @param sessionId    会话ID
     * @param currentId 当前问题Id
     * @return 下一个主问题实体
     */
    InterviewQuestion selectNextMainQuestion(@Param("sessionId") String sessionId, @Param("id") Long currentId);

    /**
     * 根据会话ID删除问题
     *
     * @param sessionId 会话ID
     * @return 影响行数
     */
    int deleteBySessionId(@Param("sessionId") String sessionId);

    /**
     * 查询某个问题的追问数量
     *
     * @param parentQuestionId 父问题ID
     * @return 追问数量
     */
    int countFollowupQuestions(@Param("parentQuestionId") Long parentQuestionId);
}