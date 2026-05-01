package com.dfl.aihrsystem.controller;

import com.dfl.aihrsystem.client.RagClient;
import com.dfl.aihrsystem.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * RAG检索控制器
 * 
 * 提供RAG（检索增强生成）相关的REST API接口，作为前端和Python RAG服务的代理：
 * - 获取检索上下文（用于面试问答）
 * - RAG搜索（用于调试）
 * 
 * 所有接口都需要用户登录认证
 * 实际的RAG逻辑由Python服务处理
 * 
 * @author AI HR System
 * @since 2026-03-22
 */
@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagClient ragClient;

    /**
     * 构造函数，通过依赖注入初始化
     * 
     * @param ragClient RAG服务客户端，用于调用Python RAG服务
     */
    @Autowired
    public RagController(RagClient ragClient) {
        this.ragClient = ragClient;
    }

    /**
     * 获取RAG检索上下文
     * 
     * 功能：
     * 1. 接收查询文本和分类
     * 2. 调用Python RAG服务进行向量检索
     * 3. 将检索结果拼接成上下文文本
     * 4. 返回拼接后的上下文
     * 
     * 使用场景：
     * - 面试官提问时，从知识库检索相关内容
     * - 将检索结果作为上下文传递给LLM
     * - 提高面试问答的准确性和相关性
     * 
     * @param request 请求体，包含：
     *               - query: 查询文本（问题）
     *               - category: 分类（作为RAG的namespace）
     * @return 检索上下文响应，包含：
     *         - context: 拼接后的上下文文本
     */
    @PostMapping("/context")
    public ApiResponse<Map<String, Object>> getContext(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        String category = request.get("category");
        
        String context = ragClient.getContext(query, category);
        
        return ApiResponse.success(Map.of("context", context));
    }

    /**
     * RAG搜索接口
     * 
     * 功能：
     * 1. 接收查询文本、分类和返回数量
     * 2. 调用Python RAG服务进行向量检索
     * 3. 返回原始的检索结果（包含相似度分数）
     * 
     * 使用场景：
     * - 后台调试RAG检索效果
     * - 查看检索到的文档片段和相似度
     * - 优化检索参数和配置
     * 
     * @param request 请求体，包含：
     *               - query: 查询文本（问题）
     *               - category: 分类（作为RAG的namespace）
     *               - top_k: 返回结果数量（可选，默认8）
     * @return 搜索结果响应，包含：
     *         - docs: 检索结果列表，每个结果包含：
     *             - content: 文本内容
     *             - score: 相似度分数（0-1之间）
     *             - metadata: 元数据信息
     */
    @PostMapping("/search")
    public ApiResponse<Map<String, Object>> search(@RequestBody Map<String, Object> request) {
        String query = (String) request.get("query");
        String category = (String) request.get("category");
        Integer topK = request.get("top_k") != null ? ((Number) request.get("top_k")).intValue() : 8;
        
        Map<String, Object> result = ragClient.search(query, category, topK);
        
        return ApiResponse.success(result);
    }
}
