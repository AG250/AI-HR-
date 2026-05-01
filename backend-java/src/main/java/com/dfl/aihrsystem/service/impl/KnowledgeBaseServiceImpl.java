package com.dfl.aihrsystem.service.impl;

import com.dfl.aihrsystem.client.RagClient;
import com.dfl.aihrsystem.constant.AnalyzeStatus;
import com.dfl.aihrsystem.dto.KbQueryDTO;
import com.dfl.aihrsystem.dto.KbUpdateDTO;
import com.dfl.aihrsystem.dto.KbUploadDTO;
import com.dfl.aihrsystem.entity.KnowledgeBaseEntity;
import com.dfl.aihrsystem.exception.BaseException;
import com.dfl.aihrsystem.mapper.KnowledgeBaseMapper;
import com.dfl.aihrsystem.service.KnowledgeBaseService;
import com.dfl.aihrsystem.utils.FileUtil;
import com.dfl.aihrsystem.vo.KbDetailVO;
import com.dfl.aihrsystem.vo.KbSummaryVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识库服务实现类
 * 
 * 提供知识库管理的核心业务逻辑，包括：
 * - 文件上传与去重
 * - 异步向量化处理
 * - 分页查询与筛选
 * - 详情查询与访问统计
 * - 信息更新
 * - 删除与重新向量化
 * 
 * 使用@Transactional保证数据一致性
 * 使用@Async实现异步向量化
 * 
 * @author AI HR System
 * @since 2026-03-22
 */
@Service
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseServiceImpl.class);

    private final KnowledgeBaseMapper knowledgeBaseMapper;
    private final RagClient ragClient;

    @Autowired
    private KnowledgeAsyncService asyncService;


    private static final String RAG_STORAGE_PATH = "D:\\Vscode-workspace\\three_end_aiHr\\rag_storage";
    /**
     * 构造函数，通过依赖注入初始化
     * 
     * @param knowledgeBaseMapper 知识库数据访问层
     * @param ragClient RAG服务客户端，用于调用Python服务
     */
    @Autowired
    public KnowledgeBaseServiceImpl(KnowledgeBaseMapper knowledgeBaseMapper, RagClient ragClient) {
        this.knowledgeBaseMapper = knowledgeBaseMapper;
        this.ragClient = ragClient;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> upload(KbUploadDTO dto, Long userId) {
        try {
            // 步骤1：获取上传的文件
            MultipartFile file = dto.getFile();
            if (file == null || file.isEmpty()) {
                throw new BaseException("文件不能为空");
            }

            // 步骤2：获取文件信息
            String originalFilename = file.getOriginalFilename();
            String name = dto.getName() != null ? dto.getName() : originalFilename;
            String category = dto.getCategory() != null ? dto.getCategory() : "default";

            logger.info("Uploading knowledge base file: {}, category: {}", originalFilename, category);

            // 步骤3：计算文件SHA-256哈希值（用于去重）
            String fileHash = FileUtil.calculateFileHash2SHA(file);

            // 步骤4：检查文件是否已存在（去重逻辑）
            KnowledgeBaseEntity existing = knowledgeBaseMapper.selectByFileHash(fileHash);
            if (existing != null) {
                // 文件已存在，直接返回已有记录
                Map<String, Object> response = new HashMap<>();
                response.put("id", existing.getId());
                response.put("status", existing.getVectorStatus());
                response.put("message", "文件已存在，复用已有数据");
                return response;
            }

            // 步骤5：创建存储目录（统一到rag_storage）
//            String storagePath = System.getProperty("user.dir") + "/rag_storage";
            //TODO 文件存储位置为硬编码
            String storagePath = RAG_STORAGE_PATH;
            File directory = new File(storagePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 步骤6：生成唯一文件名并保存文件
            String uniqueFileName = FileUtil.generateUniqueFileName(originalFilename);
            String filePath = storagePath + "/" + uniqueFileName;
            FileUtil.storeFile(file, uniqueFileName, storagePath);

            // 步骤7：构建存储URL（统一到rag_storage）
            String storageUrl = filePath;

            // 步骤8：创建知识库实体对象
            KnowledgeBaseEntity entity = new KnowledgeBaseEntity();
            entity.setFileHash(fileHash);
            entity.setName(name);
            entity.setCategory(category);
            entity.setOriginalFilename(originalFilename);
            entity.setFileSize(file.getSize());
            entity.setContentType(file.getContentType());
            entity.setStorageKey(uniqueFileName);
            entity.setStorageUrl(storageUrl);
            entity.setUploadedAt(LocalDateTime.now());
            entity.setLastAccessedAt(LocalDateTime.now());
            entity.setAccessCount(0);
            entity.setQuestionCount(0);
            entity.setVectorStatus(AnalyzeStatus.ANALYZE_PENDING);
            entity.setVectorError(null);
            entity.setChunkCount(0);

            // 步骤9：保存到数据库
            knowledgeBaseMapper.insert(entity);

            // 步骤10：异步调用Python服务进行向量化
            //TODO 异步失效
//            proxy.asyncIndexDocument(entity.getId());
            // ✅ 步骤10：事务提交后再执行异步任务
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    asyncService.asyncIndexDocument(entity.getId());
                }
            });

            // 步骤11：返回上传结果
            Map<String, Object> response = new HashMap<>();
            response.put("id", entity.getId());
            response.put("status", entity.getVectorStatus());
            response.put("message", "文件上传成功，正在向量化");
            return response;
        } catch (Exception e) {
            logger.error("Failed to upload knowledge base file", e);
            throw new BaseException("上传失败: " + e.getMessage());
        }
    }


    /*@Async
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
    }*/

    @Override
    public Map<String, Object> getList(KbQueryDTO dto) {
        try {
            // 步骤1：计算分页偏移量
            int offset = (dto.getPage() - 1) * dto.getSize();
            dto.setOffset(offset);

            // 步骤2：查询列表数据
            List<KbSummaryVO> list = knowledgeBaseMapper.selectList(dto);

            // 步骤3：查询总记录数
            int total = knowledgeBaseMapper.countByQuery(dto);

            // 步骤4：构建返回结果
            Map<String, Object> response = new HashMap<>();
            response.put("list", list);
            response.put("total", total);
            response.put("page", dto.getPage());
            response.put("size", dto.getSize());
            return response;
        } catch (Exception e) {
            logger.error("Failed to get knowledge base list", e);
            throw new BaseException("获取列表失败: " + e.getMessage());
        }
    }

    @Override
    public KbDetailVO getDetail(Long id) {
        try {
            // 步骤1：查询知识库详情
            KbDetailVO detail = knowledgeBaseMapper.selectDetailById(id);
            if (detail == null) {
                throw new BaseException("知识库记录不存在");
            }

            // 步骤2：更新访问时间和访问次数
            KnowledgeBaseEntity entity = knowledgeBaseMapper.selectById(id);
            if (entity != null) {
                entity.setLastAccessedAt(LocalDateTime.now());
                entity.setAccessCount(entity.getAccessCount() + 1);
                knowledgeBaseMapper.update(entity);
            }

            // 步骤3：返回详情
            return detail;
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to get knowledge base detail: {}", id, e);
            throw new BaseException("获取详情失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(KbUpdateDTO dto) {
        try {
            // 步骤1：查询知识库实体
            KnowledgeBaseEntity entity = knowledgeBaseMapper.selectById(dto.getId());
            if (entity == null) {
                throw new BaseException("知识库记录不存在");
            }

            // 步骤2：更新名称（如果提供）
            if (dto.getName() != null) {
                entity.setName(dto.getName());
            }

            // 步骤3：更新分类（如果提供）
            if (dto.getCategory() != null) {
                entity.setCategory(dto.getCategory());
            }

            // 步骤4：保存更新
            knowledgeBaseMapper.update(entity);

            logger.info("Knowledge base updated: {}", dto.getId());
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to update knowledge base: {}", dto.getId(), e);
            throw new BaseException("更新失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        try {
            // 步骤1：查询知识库实体
            KnowledgeBaseEntity entity = knowledgeBaseMapper.selectById(id);
            if (entity == null) {
                throw new BaseException("知识库记录不存在");
            }

            // 步骤2：调用Python服务删除向量数据，传递category参数
            ragClient.deleteDocument(entity.getFileHash(), entity.getCategory());

            // 步骤3：删除数据库记录
            knowledgeBaseMapper.deleteById(id);

            logger.info("Knowledge base deleted: {}, category: {}", id, entity.getCategory());
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to delete knowledge base: {}", id, e);
            throw new BaseException("删除失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reIndex(Long id) {
        try {
            // 步骤1：查询知识库实体
            KnowledgeBaseEntity entity = knowledgeBaseMapper.selectById(id);
            if (entity == null) {
                throw new BaseException("知识库记录不存在");
            }

            // 步骤2：更新状态为处理中
            entity.setVectorStatus(AnalyzeStatus.ANALYZE_PROCESSING);
            entity.setVectorError(null);
            knowledgeBaseMapper.update(entity);

            // 步骤3：异步调用向量化
            asyncService.asyncIndexDocument(id);

            logger.info("Knowledge base re-index initiated: {}", id);
        } catch (BaseException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Failed to re-index knowledge base: {}", id, e);
            throw new BaseException("重新向量化失败: " + e.getMessage());
        }
    }
}
