package com.dfl.aihrsystem.client;

import com.dfl.aihrsystem.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * RAG服务客户端
 * 
 * 负责与Python RAG服务进行HTTP通信，提供以下功能：
 * - 文档向量化（调用Python服务进行embedding和向量存储）
 * - 删除向量数据
 * - 获取检索上下文
 * - RAG搜索
 * 
 * 使用RestTemplate进行HTTP请求
 * 服务地址通过配置文件注入
 * 
 * @author AI HR System
 * @since 2026-03-22
 */
@Component
public class RagClient {

    private static final Logger logger = LoggerFactory.getLogger(RagClient.class);

    @Value("${rag.service.url:http://localhost:8000}")
    private String ragServiceUrl;

    private final RestTemplate restTemplate;

    /**
     * 构造函数，初始化RestTemplate
     * 
     * RestTemplate用于发送HTTP请求到Python RAG服务
     */
    public RagClient() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * 调用Python服务进行文档向量化
     * 
     * 流程：
     * 1. 构建请求参数（file_url, category, file_hash）
     * 2. 发送POST请求到 /rag/index
     * 3. 解析响应获取分块数量
     * 
     * @param fileUrl 文件存储URL
     * @param category 分类（作为RAG的namespace）
     * @param fileHash 文件SHA-256哈希值
     * @return 分块数量，失败返回0
     * @throws RuntimeException 向量化失败时抛出异常
     */
    public Integer indexDocument(String fileUrl, String category, String fileHash) {
        try {
            // 步骤1：构建请求URL
            String url = ragServiceUrl + "/rag/index";
            
            // 步骤2：构建请求体
            Map<String, String> request = new HashMap<>();
            request.put("file_url", fileUrl);
            request.put("category", category);
            request.put("file_hash", fileHash);
            
            // 步骤3：设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 步骤4：构建HTTP实体
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);
            
            // 步骤5：发送POST请求
            ResponseEntity<ApiResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                ApiResponse.class
            );
            
            // 步骤6：解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
                return (Integer) data.get("chunkCount");
            }
            
            return 0;
        } catch (Exception e) {
            logger.error("Failed to index document: {}", fileUrl, e);
            throw new RuntimeException("向量化失败: " + e.getMessage());
        }
    }

    /**
     * 调用Python服务删除文档向量数据
     * 
     * 流程：
     * 1. 构建请求参数（file_hash, category）
     * 2. 发送POST请求到 /rag/delete
     * 3. Python服务按file_hash和category删除Qdrant中的向量数据
     * 
     * @param fileHash 文件SHA-256哈希值
     * @param category 分类（作为RAG的namespace）
     * @throws RuntimeException 删除失败时抛出异常
     */
    public void deleteDocument(String fileHash, String category) {
        try {
            // 步骤1：构建请求URL
            String url = ragServiceUrl + "/rag/delete";
            
            // 步骤2：构建请求体
            Map<String, String> request = new HashMap<>();
            request.put("file_hash", fileHash);
            request.put("category", category);
            
            // 步骤3：设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 步骤4：构建HTTP实体
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);
            
            // 步骤5：发送POST请求
            restTemplate.exchange(url, HttpMethod.POST, entity, ApiResponse.class);
            
            // 步骤6：记录日志
            logger.info("Document deleted from RAG: fileHash={}, category={}", fileHash, category);
        } catch (Exception e) {
            logger.error("Failed to delete document from RAG: fileHash={}, category={}", fileHash, category, e);
            throw new RuntimeException("删除向量数据失败: " + e.getMessage());
        }
    }

    /**
     * 调用Python服务获取检索上下文
     * 
     * 流程：
     * 1. 构建请求参数（query, category）
     * 2. 发送POST请求到 /rag/context
     * 3. Python服务进行RAG检索并返回拼接后的上下文
     * 
     * @param query 查询文本
     * @param category 分类（作为RAG的namespace）
     * @return 拼接后的上下文文本，失败返回空字符串
     * @throws RuntimeException 检索失败时抛出异常
     */
    public String getContext(String query, String category) {
        try {
            // 步骤1：构建请求URL
            String url = ragServiceUrl + "/rag/context";
            
            // 步骤2：构建请求体
            Map<String, String> request = new HashMap<>();
            request.put("query", query);
            request.put("category", category);
            
            // 步骤3：设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 步骤4：构建HTTP实体
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);
            
            // 步骤5：发送POST请求
            ResponseEntity<ApiResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                ApiResponse.class
            );
            
            // 步骤6：解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().getData();
                return (String) data.get("context");
            }
            
            return "";
        } catch (Exception e) {
            logger.error("Failed to get context from RAG: query={}, category={}", query, category, e);
            throw new RuntimeException("检索上下文失败: " + e.getMessage());
        }
    }

    /**
     * 调用Python服务进行RAG搜索
     * 
     * 流程：
     * 1. 构建请求参数（query, category, top_k）
     * 2. 发送POST请求到 /rag/search
     * 3. Python服务进行向量检索并返回原始结果（含score）
     * 
     * @param query 查询文本
     * @param category 分类（作为RAG的namespace）
     * @param topK 返回结果数量，默认8
     * @return 搜索结果Map，包含docs数组，失败返回空Map
     * @throws RuntimeException 搜索失败时抛出异常
     */
    public Map<String, Object> search(String query, String category, Integer topK) {
        try {
            // 步骤1：构建请求URL
            String url = ragServiceUrl + "/rag/search";
            
            // 步骤2：构建请求体
            Map<String, Object> request = new HashMap<>();
            request.put("query", query);
            request.put("category", category);
            request.put("top_k", topK);
            
            // 步骤3：设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // 步骤4：构建HTTP实体
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            // 步骤5：发送POST请求
            ResponseEntity<ApiResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                ApiResponse.class
            );
            
            // 步骤6：解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return (Map<String, Object>) response.getBody().getData();
            }
            
            return new HashMap<>();
        } catch (Exception e) {
            logger.error("Failed to search RAG: query={}, category={}", query, category, e);
            throw new RuntimeException("RAG搜索失败: " + e.getMessage());
        }
    }
}
