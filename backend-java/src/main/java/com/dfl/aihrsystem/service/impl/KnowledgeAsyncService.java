package com.dfl.aihrsystem.service.impl;

import com.dfl.aihrsystem.client.RagClient;
import com.dfl.aihrsystem.constant.AnalyzeStatus;
import com.dfl.aihrsystem.entity.KnowledgeBaseEntity;
import com.dfl.aihrsystem.mapper.KnowledgeBaseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 此类包含asyncIndexDocument的异步方法，解决KnowledgeBaseServiceImpl的异步注解失效问题
 */
@Service
public class KnowledgeAsyncService {

    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Autowired
    private RagClient ragClient;

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeAsyncService.class);



    /**
     * 异步向量化文档
     *
     * 使用@Async注解实现异步执行，不阻塞主线程
     *
     * 流程：
     * 1. 更新状态为PROCESSING
     * 2. 调用Python服务进行向量化
     * 3. 更新分块数量和状态为COMPLETED
     * 4. 如果失败，更新状态为FAILED并记录错误信息
     *
     * @param id 知识库记录ID
     */
    @Async
    public void asyncIndexDocument(Long id) {
        try {
            // 步骤1：查询知识库实体
            KnowledgeBaseEntity entity = knowledgeBaseMapper.selectById(id);
            if (entity == null) {
                logger.warn("Knowledge base entity not found: {}", id);
                return;
            }

            // 步骤2：更新状态为处理中
            entity.setVectorStatus(AnalyzeStatus.ANALYZE_PROCESSING);
            knowledgeBaseMapper.update(entity);

            logger.info("Starting RAG indexing for document: {}, file: {}", id, entity.getStorageUrl());

            // 步骤3：调用Python服务进行向量化
            Integer chunkCount = ragClient.indexDocument(
                    entity.getStorageUrl(),
                    entity.getCategory(),
                    entity.getFileHash()
            );

            // 步骤4：更新分块数量和状态为已完成
            entity.setChunkCount(chunkCount);
            entity.setVectorStatus(AnalyzeStatus.ANALYZE_COMPLETED);
            entity.setVectorError(null);
            knowledgeBaseMapper.update(entity);

            logger.info("RAG indexing completed for document: {}, chunks: {}", id, chunkCount);
        } catch (Exception e) {
            logger.error("Failed to index document: {}", id, e);

            // 步骤5：处理失败情况，更新错误状态
            try {
                KnowledgeBaseEntity entity = knowledgeBaseMapper.selectById(id);
                if (entity != null) {
                    entity.setVectorStatus(AnalyzeStatus.ANALYZE_FAILED);
                    entity.setVectorError(e.getMessage());
                    knowledgeBaseMapper.update(entity);
                }
            } catch (Exception ex) {
                logger.error("Failed to update error status for document: {}", id, ex);
            }
        }
    }
}