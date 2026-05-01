package com.dfl.aihrsystem.controller;

import com.dfl.aihrsystem.common.ApiResponse;
import com.dfl.aihrsystem.dto.KbQueryDTO;
import com.dfl.aihrsystem.dto.KbUpdateDTO;
import com.dfl.aihrsystem.dto.KbUploadDTO;
import com.dfl.aihrsystem.service.KnowledgeBaseService;
import com.dfl.aihrsystem.utils.UserHolder;
import com.dfl.aihrsystem.vo.KbDetailVO;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 知识库管理控制器
 * 
 * 提供知识库文档管理的REST API接口，包括：
 * - 文件上传与去重
 * - 分页查询与筛选
 * - 详情查询
 * - 信息更新
 * - 删除与重新向量化
 * 
 * 所有接口都需要用户登录认证
 * 
 * @author AI HR System
 * @since 2026-03-22
 */
@RestController
@RequestMapping("/api/knowledge-base")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    /**
     * 构造函数，通过依赖注入初始化
     * 
     * @param knowledgeBaseService 知识库服务层
     */
    public KnowledgeBaseController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    /**
     * 上传知识库文档
     * 
     * 功能：
     * 1. 接收文件上传请求
     * 2. 获取当前登录用户ID
     * 3. 调用服务层处理上传逻辑
     * 4. 返回上传结果（包含ID和状态）
     * 
     * 流程：
     * - 文件去重检查（SHA-256）
     * - 保存文件到本地存储
     * - 保存记录到数据库
     * - 异步调用Python服务进行向量化
     * 
     * @param dto 上传请求对象，包含：
     *             - file: 上传的文件（MultipartFile）
     *             - name: 知识库名称（可选）
     *             - category: 分类（可选）
     * @return 上传结果，包含：
     *         - id: 知识库记录ID
     *         - status: 向量化状态
     *         - message: 提示信息
     */
    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ApiResponse<Map<String, Object>> upload(@ModelAttribute KbUploadDTO dto) {
        Long userId = UserHolder.getCurrentId();
        Map<String, Object> result = knowledgeBaseService.upload(dto, userId);
        return ApiResponse.success(result);
    }

    /**
     * 分页查询知识库列表
     * 
     * 功能：
     * 1. 接收查询条件（关键词、分类、状态、分页参数）
     * 2. 调用服务层查询数据
     * 3. 返回分页结果
     * 
     * 支持的筛选条件：
     * - keyword: 关键词（名称或分类）
     * - category: 分类
     * - status: 向量化状态
     * 
     * @param dto 查询条件对象，包含：
     *             - keyword: 关键词
     *             - category: 分类
     *             - status: 状态
     *             - page: 页码
     *             - size: 每页大小
     * @return 分页查询结果，包含：
     *         - list: 知识库摘要VO列表
     *         - total: 总记录数
     *         - page: 当前页码
     *         - size: 每页大小
     */
    @GetMapping("/list")
    public ApiResponse<Map<String, Object>> getList(KbQueryDTO dto) {
        Map<String, Object> result = knowledgeBaseService.getList(dto);
        return ApiResponse.success(result);
    }

    /**
     * 获取知识库详情
     * 
     * 功能：
     * 1. 根据ID查询知识库详情
     * 2. 同时更新访问时间和访问次数
     * 3. 返回完整详情信息
     * 
     * @param id 知识库记录ID
     * @return 知识库详情VO对象，包含：
     *         - 基本信息（名称、分类、文件类型等）
     *         - 文件信息（大小、存储URL）
     *         - 向量化信息（状态、分块数量、错误信息）
     *         - 访问统计（访问次数、最后访问时间）
     */
    @GetMapping("/{id}")
    public ApiResponse<KbDetailVO> getDetail(@PathVariable Long id) {
        KbDetailVO detail = knowledgeBaseService.getDetail(id);
        return ApiResponse.success(detail);
    }

    /**
     * 更新知识库信息
     * 
     * 功能：
     * 1. 接收更新请求（ID、名称、分类）
     * 2. 调用服务层更新数据
     * 3. 返回成功响应
     * 
     * 支持更新的字段：
     * - name: 知识库名称
     * - category: 分类
     * 
     * @param id 知识库记录ID
     * @param dto 更新请求对象，包含：
     *             - name: 新名称（可选）
     *             - category: 新分类（可选）
     * @return 成功响应
     */
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody KbUpdateDTO dto) {
        dto.setId(id);
        knowledgeBaseService.update(dto);
        return ApiResponse.success();
    }

    /**
     * 删除知识库记录
     * 
     * 功能：
     * 1. 根据ID删除数据库记录
     * 2. 调用Python服务删除对应的向量数据
     * 3. 返回成功响应
     * 
     * 流程：
     * - 删除MySQL中的知识库记录
     * - 删除Qdrant中的向量数据
     * 
     * @param id 知识库记录ID
     * @return 成功响应
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        knowledgeBaseService.delete(id);
        return ApiResponse.success();
    }

    /**
     * 重新向量化知识库文档
     * 
     * 功能：
     * 1. 根据ID更新状态为PROCESSING
     * 2. 清空错误信息
     * 3. 异步调用Python服务重新向量化
     * 4. 返回成功响应
     * 
     * 使用场景：
     * - 向量化失败后重试
     * - 文档内容更新后重新索引
     * - 向量化参数调整后重新索引
     * 
     * @param id 知识库记录ID
     * @return 成功响应
     */
    @PostMapping("/{id}/re-index")
    public ApiResponse<Void> reIndex(@PathVariable Long id) {
        knowledgeBaseService.reIndex(id);
        return ApiResponse.success();
    }
}
