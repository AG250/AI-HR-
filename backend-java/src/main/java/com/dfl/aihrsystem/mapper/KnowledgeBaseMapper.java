package com.dfl.aihrsystem.mapper;

import com.dfl.aihrsystem.dto.KbQueryDTO;
import com.dfl.aihrsystem.entity.KnowledgeBaseEntity;
import com.dfl.aihrsystem.vo.KbDetailVO;
import com.dfl.aihrsystem.vo.KbSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 知识库数据访问接口
 * 
 * 提供知识库实体的CRUD操作，包括：
 * - 基础增删改查
 * - 分页查询
 * - 文件哈希去重查询
 * 
 * @author AI HR System
 * @since 2026-03-22
 */
@Mapper
public interface KnowledgeBaseMapper {
    
    /**
     * 插入知识库实体
     * 
     * @param entity 知识库实体对象，包含所有字段信息
     * @return 影响的行数，成功返回1，失败返回0
     */
    int insert(KnowledgeBaseEntity entity);
    
    /**
     * 根据ID查询知识库实体
     * 
     * @param id 知识库记录的主键ID
     * @return 知识库实体对象，如果不存在返回null
     */
    KnowledgeBaseEntity selectById(@Param("id") Long id);
    
    /**
     * 根据文件哈希值查询知识库实体
     * 
     * 用于文件去重，判断文件是否已经上传过
     * 
     * @param fileHash 文件的SHA-256哈希值
     * @return 知识库实体对象，如果不存在返回null
     */
    KnowledgeBaseEntity selectByFileHash(@Param("fileHash") String fileHash);
    
    /**
     * 更新知识库实体
     * 
     * 支持更新名称、分类、向量化状态、错误信息、分块数量等字段
     * 
     * @param entity 知识库实体对象，ID字段必须存在
     * @return 影响的行数，成功返回1，失败返回0
     */
    int update(KnowledgeBaseEntity entity);
    
    /**
     * 根据ID删除知识库记录
     * 
     * @param id 知识库记录的主键ID
     * @return 影响的行数，成功返回1，失败返回0
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 分页查询知识库列表
     * 
     * 支持按关键词、分类、状态进行筛选
     * 按上传时间倒序排列
     * 
     * @param dto 查询条件对象，包含：
     *               - keyword: 关键词（名称或分类）
     *               - category: 分类
     *               - status: 向量化状态
     *               - page: 页码
     *               - size: 每页大小
     *               - offset: 偏移量（自动计算）
     * @return 知识库摘要VO列表
     */
    List<KbSummaryVO> selectList(@Param("dto") KbQueryDTO dto);
    
    /**
     * 根据ID查询知识库详情
     * 
     * 返回完整的信息，包括文件大小、存储URL、分块数量、错误信息等
     * 
     * @param id 知识库记录的主键ID
     * @return 知识库详情VO对象，如果不存在返回null
     */
    KbDetailVO selectDetailById(@Param("id") Long id);
    
    /**
     * 统计符合条件的知识库记录数量
     * 
     * 用于分页查询时计算总页数
     * 
     * @param dto 查询条件对象，包含：
     *               - keyword: 关键词（名称或分类）
     *               - category: 分类
     *               - status: 向量化状态
     * @符合条件的记录总数
     */
    int countByQuery(@Param("dto") KbQueryDTO dto);
}
