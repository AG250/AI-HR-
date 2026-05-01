package com.dfl.aihrsystem.service;

import com.dfl.aihrsystem.dto.KbQueryDTO;
import com.dfl.aihrsystem.dto.KbUpdateDTO;
import com.dfl.aihrsystem.dto.KbUploadDTO;
import com.dfl.aihrsystem.vo.KbDetailVO;
import com.dfl.aihrsystem.vo.KbSummaryVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 知识库服务接口
 * 
 * 定义知识库管理的业务逻辑，包括：
 * - 文件上传与去重
 * - 分页查询与筛选
 * - 详情查询
 * - 信息更新
 * - 删除与重新向量化
 * 
 * @author AI HR System
 * @since 2026-03-22
 */
public interface KnowledgeBaseService {
    
    /**
     * 上传知识库文档
     * 
     * 流程：
     * 1. 验证文件不为空
     * 2. 计算文件SHA-256哈希值
     * 3. 检查文件是否已存在（去重）
     * 4. 保存文件到本地存储
     * 5. 保存记录到数据库（状态为PENDING）
     * 6. 异步调用Python服务进行向量化
     * 
     * @param dto 上传请求对象，包含：
     *             - file: 上传的文件
     *             - name: 知识库名称（可选）
     *             - category: 分类（可选）
     * @param userId 当前登录用户ID
     * @return 上传结果Map，包含：
     *         - id: 知识库记录ID
     *         - status: 向量化状态
     *         - message: 提示信息
     */
    Map<String, Object> upload(KbUploadDTO dto, Long userId);
    
    /**
     * 分页查询知识库列表
     * 
     * 支持按以下条件筛选：
     * - 关键词（名称或分类）
     * - 分类
     * - 向量化状态
     * 
     * @param dto 查询条件对象，包含：
     *             - keyword: 关键词
     *             - category: 分类
     *             - status: 状态
     *             - page: 页码
     *             - size: 每页大小
     * @return 查询结果Map，包含：
     *         - list: 知识库摘要VO列表
     *         - total: 总记录数
     *         - page: 当前页码
     *         - size: 每页大小
     */
    Map<String, Object> getList(KbQueryDTO dto);
    
    /**
     * 获取知识库详情
     * 
     * 同时更新访问时间和访问次数
     * 
     * @param id 知识库记录ID
     * @return 知识库详情VO对象
     */
    KbDetailVO getDetail(Long id);
    
    /**
     * 更新知识库信息
     * 
     * 支持更新：
     * - 名称
     * - 分类
     * 
     * @param dto 更新请求对象，包含：
     *             - id: 知识库记录ID
     *             - name: 新名称（可选）
     *             - category: 新分类（可选）
     */
    void update(KbUpdateDTO dto);
    
    /**
     * 删除知识库记录
     * 
     * 流程：
     * 1. 删除数据库记录
     * 2. 调用Python服务删除对应的向量数据
     * 
     * @param id 知识库记录ID
     */
    void delete(Long id);
    
    /**
     * 重新向量化知识库文档
     * 
     * 流程：
     * 1. 更新状态为PROCESSING
     * 2. 清空错误信息
     * 3. 异步调用Python服务重新向量化
     * 
     * @param id 知识库记录ID
     */
    void reIndex(Long id);
}
