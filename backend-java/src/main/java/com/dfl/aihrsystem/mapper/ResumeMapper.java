package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.entity.Resume;
import com.dfl.aihrsystem.vo.ResumeListItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ResumeMapper {
    /**
     * 插入一条新的简历记录
     * @param resume 简历实体
     * @return 影响行数
     */
    int insert(Resume resume);

    /**
     * 根据ID查询简历
     * @param id 简历ID
     * @return 简历实体
     */
    Resume selectById(@Param("id") Long id);

    /**
     * 根据文件哈希值统计数量
     * @param fileHash 文件哈希值
     * @return 数量
     */
    int countByFileHash(@Param("fileHash") String fileHash);

    /**
     * 根据文件哈希值和状态查询简历
     * @param fileHash 文件哈希值
     * @param status 状态
     * @return 简历实体
     */
    Resume selectByFileHashAndStatus(@Param("fileHash") String fileHash, @Param("status") String status);

    /**
     * 更新简历信息
     * @param resume 简历实体
     * @return 影响行数
     */
    int update(Resume resume);

    /**
     * 查询所有简历列表
     * @return 简历列表
     */
    List<ResumeListItemVO> selectResumeList();

    /**
     * 根据ID删除简历
     * @param id 简历ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
}
