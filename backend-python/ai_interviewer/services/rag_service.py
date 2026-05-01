"""
RAG 服务（简化版）- 专注核心向量检索能力

提供统一的 RAG 服务接口，包括：
- 文档向量化
- 基础向量检索
- 删除向量数据
- 结果过滤（按 score_threshold）
- Redis 缓存支持

核心架构（面试讲解重点）：
1. 向量检索：使用 similarity_search_with_relevance_scores
2. Chunk 切分：优先规则切分（问题/空行/标题）+ fallback 长度切分
3. Filter：业务隔离能力（rag_namespace + is_rag_data）
4. 结果处理 Pipeline：retrieve -> deduplicate -> score_threshold -> 排序 -> top_k

简化说明：
- ❌ 删除 MultiQueryRetriever（复杂但不稳定）
- ❌ 删除 HyDE（复杂度高、效果不稳定）
- ✅ 保留核心向量检索能力
- ✅ 提升稳定性和可解释性
"""
import threading
import asyncio
import hashlib
import re
import logging
from typing import List, Dict, Any, Optional

import os
import sys
import math

sys.path.append(os.path.join(os.path.dirname(__file__), '..', '..'))

from qdrant_client import QdrantClient
from qdrant_client.http import models as qdrant_models
from qdrant_client.http.models import Filter, FieldCondition, MatchValue, VectorParams, Distance

from langchain_qdrant import QdrantVectorStore
# from langchain_community.embeddings import HuggingFaceEmbeddings
from langchain_huggingface import HuggingFaceEmbeddings
from langchain_text_splitters import RecursiveCharacterTextSplitter
from langchain_community.document_loaders import TextLoader, PyPDFLoader
from sentence_transformers import CrossEncoder

from .redis_cache import redis_cache

logger = logging.getLogger(__name__)


class QdrantConnectionManager:
    """
    Qdrant 连接管理器
    
    负责管理 Qdrant 向量存储的连接，确保全局只有一个连接实例
    """
    _instance = None
    _vectorstore = None
    _client = None
    _embeddings = None
    _lock = threading.Lock()
    _collection_name = None

    def __new__(cls):
        if cls._instance is None:
            with cls._lock:
                if cls._instance is None:
                    cls._instance = super().__new__(cls)
                    cls._instance._initialized = False
        return cls._instance

    def _init_connection(self):
        if not self._initialized:
            url = os.getenv("QDRANT_URL")
            if not url:
                raise ValueError("Qdrant数据库URL未配置，请设置QDRANT_URL环境变量")

            # 从环境变量读取 collection 名称
            collection_name = os.getenv("QDRANT_COLLECTION")
            if not collection_name:
                raise ValueError("必须设置环境变量 QDRANT_COLLECTION")

            raw_timeout = os.getenv("QDRANT_TIMEOUT", "30")

            try:
                timeout_val = float(raw_timeout)
            except ValueError:
                timeout_val = 30.0
                logger.warning("QDRANT_TIMEOUT 格式错误，已回退至默认值 30")

            logger.info("正在创建全局唯一的数据库连接池...")
            
            self._embeddings = HuggingFaceEmbeddings(
                model_name="BAAI/bge-small-zh-v1.5",
                model_kwargs={'device': 'cpu'},
                encode_kwargs={'normalize_embeddings': True}
            )

            self._client = QdrantClient(
                url=url,
                api_key=os.getenv("QDRANT_API_KEY"),
                timeout=timeout_val,
                prefer_grpc=False
            )

            # 确保 collection 存在且维度正确
            self._ensure_collection(collection_name)
            self._collection_name = collection_name

            self._vectorstore = QdrantVectorStore(
                client=self._client,
                collection_name=self._collection_name,
                embedding=self._embeddings
            )

            self._ensure_payload_indexes()

            logger.info("连接初始化完成")

            self._initialized = True

    def _ensure_collection(self, collection_name: str):
        """
        确保 collection 存在且维度正确
        
        Args:
            collection_name: 集合名称
            
        Raises:
            RuntimeError: 如果 collection 维度不匹配
        """
        try:
            collections = self._client.get_collections().collections
            existing = [c.name for c in collections]

            if collection_name not in existing:
                logger.info(f"创建 collection: {collection_name}")

                self._client.create_collection(
                    collection_name=collection_name,
                    vectors_config=VectorParams(
                        size=512,  # 当前 embedding 维度
                        distance=Distance.COSINE
                    )
                )

                logger.info("collection 创建成功")
                return

            # 已存在 → 校验维度
            info = self._client.get_collection(collection_name)
            vector_size = info.config.params.vectors.size

            if vector_size != 512:
                raise RuntimeError(
                    f"Qdrant collection 维度不匹配: 当前={vector_size}, 期望=512，请删除该 collection 或更换名称"
                )

            logger.info(f"collection 已存在且维度正确: {collection_name}")

        except Exception as e:
            logger.error(f"collection 初始化失败: {e}")
            raise

    # def _ensure_payload_indexes(self):
    #     """确保必要的元数据字段已建立索引，防止过滤删除时报错"""
    #     collection_name = self._collection_name

    #     logger.info(f"正在检查字段索引: file_hash, rag_namespace")
        
    #     try:
    #         self._client.create_payload_index(
    #             collection_name=collection_name,
    #             field_name="file_hash",
    #             field_schema=qdrant_models.PayloadSchemaType.KEYWORD,
    #         )

    #         self._client.create_payload_index(
    #             collection_name=collection_name,
    #             field_name="rag_namespace",
    #             field_schema=qdrant_models.PayloadSchemaType.KEYWORD,
    #         )
    #     except Exception as e:
    #         logger.warning(f"索引创建失败（可能已存在）: {e}")
    def _ensure_payload_indexes(self):
        """确保必要的元数据字段已建立索引，防止过滤删除时报错"""
        collection_name = self._collection_name

        # 定义需要索引的字段及其类型
        # 格式：(字段名, 索引类型)
        index_configs = [
            ("metadata.file_hash", qdrant_models.PayloadSchemaType.KEYWORD),
            ("metadata.rag_namespace", qdrant_models.PayloadSchemaType.KEYWORD),
            ("metadata.memory_type", qdrant_models.PayloadSchemaType.KEYWORD),
            ("metadata.category", qdrant_models.PayloadSchemaType.KEYWORD),
            ("metadata.data_source", qdrant_models.PayloadSchemaType.KEYWORD),  # <--- 新增这次报错的字段
            ("metadata.is_rag_data", qdrant_models.PayloadSchemaType.BOOL),  # 新增：布尔索引
        ]

        for field_name, schema_type in index_configs:
            try:
                logger.info(f"正在检查/创建索引: {field_name} ({schema_type})")
                self._client.create_payload_index(
                    collection_name=collection_name,
                    field_name=field_name,
                    field_schema=schema_type,
                )
            except Exception as e:
                # 如果索引已存在，Qdrant 通常会报 400 但内容是 "Index already exists"
                # 这里记录为 debug 即可
                logger.debug(f"字段 {field_name} 索引处理跳过: {e}")
    @classmethod
    def get_instance(cls) -> 'QdrantConnectionManager':
        """外部获取单例的唯一入口"""
        instance = cls() 
        instance._init_connection()
        return instance

    def get_vectorstore(self) -> QdrantVectorStore:
        if self._vectorstore is None:
            raise RuntimeError("Qdrant vectorstore 未初始化成功")
        return self._vectorstore

    def get_embeddings(self):
        if self._embeddings is None:
            raise RuntimeError("Embeddings 未初始化成功")
        return self._embeddings

    def get_client(self) -> QdrantClient:
        """获取 QdrantClient 实例，用于直接操作"""
        if self._client is None:
            raise RuntimeError("Qdrant client 未初始化成功")
        return self._client


class RagService:
    """
    RAG 服务（简化版）- 专注核心向量检索能力
    
    核心架构（面试讲解重点）：
    1. 向量检索：使用 similarity_search_with_relevance_scores
    2. Chunk 切分：优先规则切分（问题/空行/标题）+ fallback 长度切分
    3. Filter：业务隔离能力（rag_namespace + is_rag_data）
    4. 结果处理 Pipeline：retrieve -> deduplicate -> score_threshold -> 排序 -> top_k
    
    简化说明：
    - ❌ 删除 MultiQueryRetriever（复杂但不稳定）
    - ❌ 删除 HyDE（复杂度高、效果不稳定）
    - ✅ 保留核心向量检索能力
    - ✅ 提升稳定性和可解释性
    """
    _instance = None
    _initialized = False

    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
            cls._instance._initialized = False
        return cls._instance

    def _init(self):
        if not self._initialized:
            logger.info("初始化RAG服务...")
            
            self._connection_manager = QdrantConnectionManager.get_instance()
            self._vectorstore = self._connection_manager.get_vectorstore()
            self._embeddings = self._connection_manager.get_embeddings()
            self._client = self._connection_manager.get_client()
            
            self._text_splitter = RecursiveCharacterTextSplitter(
                chunk_size=1000,
                chunk_overlap=200,
                length_function=len,
            )
            
            self._retriever = self._vectorstore.as_retriever(
                search_kwargs={"k": 8}
            )
            
            self._reranker = CrossEncoder("BAAI/bge-reranker-base")
            
            self._initialized = True
            
            logger.info("RAG服务初始化完成")

    def _build_filter(
        self,
        category: str,
        only_rag_data: bool = True
    ) -> Optional[Filter]:
        """
        构建符合 Qdrant 规范的 Filter 对象
        
        这是系统的"业务隔离能力"，非常重要（面试加分点）
        
        Args:
            category: 分类（作为 RAG 的 namespace）
            only_rag_data: 是否只返回 RAG 数据
        
        Returns:
            Filter 对象或 None
        """
        if not only_rag_data:
            logger.info("Filter: only_rag_data=False, 返回None(不过滤)")
            return None
        
        filter_obj = Filter(
            must=[
                FieldCondition(key="metadata.rag_namespace", match=MatchValue(value=category)),
                FieldCondition(key="metadata.is_rag_data", match=MatchValue(value=True))
            ]
        )
        logger.info(f"Filter: 构建Filter, category={category}")
        return filter_obj

    def _normalize_result(
        self,
        doc,
        similarity: float
    ) -> Dict[str, Any]:
        """
        统一结果结构
        
        Args:
            doc: LangChain Document 对象
            similarity: 相似度分数（0-1，越大越相似）
        
        Returns:
            统一格式的结果字典
        """
        return {
            "text": doc.page_content,
            "similarity": float(similarity),
            "metadata": doc.metadata
        }

    def _filter_results_by_score(
        self,
        results: List[Dict[str, Any]],
        score_threshold: float
    ) -> List[Dict[str, Any]]:
        """
        按相似度阈值过滤结果
        
        Args:
            results: 检索结果列表（包含 similarity 字段）
            score_threshold: 相似度阈值
        
        Returns:
            过滤后的结果列表
        """
        filtered = [
            result for result in results
            if result.get('similarity', 0.0) >= score_threshold
        ]
        
        if len(filtered) < len(results):
            logger.info(f"结果过滤: {len(results)} -> {len(filtered)} (threshold={score_threshold})")
        
        return filtered

    def _deduplicate_results(
        self,
        results: List[Dict[str, Any]]
    ) -> List[Dict[str, Any]]:
        """
        去重相似的结果（基于文本去重）
        
        Args:
            results: 检索结果列表
        
        Returns:
            去重后的结果列表
        """
        if len(results) <= 1:
            return results
        
        seen_texts = set()
        deduplicated = []
        
        for result in results:
            text = result.get('text', '')
            if text and text not in seen_texts:
                seen_texts.add(text)
                deduplicated.append(result)
        
        if len(deduplicated) < len(results):
            logger.info(f"结果去重（文本）: {len(results)} -> {len(deduplicated)}")
        
        return deduplicated

    def _sort_results_by_score(
        self,
        results: List[Dict[str, Any]]
    ) -> List[Dict[str, Any]]:
        """
        按相似度排序结果
        
        Args:
            results: 检索结果列表
        
        Returns:
            排序后的结果列表（similarity 降序）
        """
        return sorted(results, key=lambda x: x.get('similarity', 0.0), reverse=True)

    def _load_documents(self, file_paths: List[str]) -> List:
        """
        加载文档
        
        Args:
            file_paths: 文件路径列表
        
        Returns:
            文档列表
        """
        documents = []
        for file_path in file_paths:
            if file_path.endswith('.pdf'):
                loader = PyPDFLoader(file_path)
            else:
                loader = TextLoader(file_path, encoding='utf-8')
            documents.extend(loader.load())
        return documents

    def split_markdown_by_header(self, text: str) -> List[str]:
        """
        按 Markdown 一级标题切分文本
        
        每个 chunk = 一个完整问题块
        
        Args:
            text: 原始文本
        
        Returns:
            切分后的文本列表
        """
        pattern = r'\n#\s+.+?\n'
        matches = list(re.finditer(pattern, text))
        
        chunks = []
        for i, match in enumerate(matches):
            start = match.start()
            end = matches[i + 1].start() if i + 1 < len(matches) else len(text)
            chunk = text[start:end].strip()
            if len(chunk) > 50:
                if len(chunk) > 1000:
                    sub_chunks = self._text_splitter.split_text(chunk)
                    chunks.extend(sub_chunks)
                else:
                    chunks.append(chunk)
        
        if not chunks:
            chunks = [text]
        
        return chunks
    
    def _split_documents_by_rules(self, documents: List, category: str, file_hash_map: Dict[str, str]) -> List[Dict]:
        """
        按 Markdown 一级标题切分文档
        
        优先按标题切分：如果 chunk 过大（>1000字符），使用 RecursiveCharacterTextSplitter 做二次切分
        
        Args:
            documents: 文档列表
            category: 分类
            file_hash_map: 文件哈希映射
        
        Returns:
            切分后的文档列表
        """
        chunks = []
        
        for doc in documents:
            source_path = doc.metadata.get('source', '')
            text = doc.page_content
            
            if not text.strip():
                continue
            
            rule_chunks = self.split_markdown_by_header(text)
            
            for chunk_text in rule_chunks:
                if not chunk_text.strip():
                    continue
                
                chunk = doc.__class__(page_content=chunk_text, metadata=doc.metadata.copy())
                chunk.metadata['rag_namespace'] = category
                chunk.metadata['memory_type'] = 'rag_chunk'
                chunk.metadata['is_rag_data'] = True
                chunk.metadata['data_source'] = 'rag_pipeline'
                
                if source_path in file_hash_map:
                    chunk.metadata['file_hash'] = file_hash_map[source_path]
                
                chunks.append(chunk)
        
        if not chunks:
            logger.info("标题切分失败，fallback 到长度切分")
            return self._split_documents_by_length(documents, category, file_hash_map)
        
        logger.info(f"标题切分完成: {len(chunks)}个分块")
        return chunks

    def _split_documents_by_length(self, documents: List, category: str, file_hash_map: Dict[str, str]) -> List[Dict]:
        """
        按长度切分文档（fallback）
        
        Args:
            documents: 文档列表
            category: 分类
            file_hash_map: 文件哈希映射
        
        Returns:
            切分后的文档列表
        """
        chunks = self._text_splitter.split_documents(documents)
        
        result = []
        for chunk in chunks:
            source_path = chunk.metadata.get('source', '')
            chunk.metadata['rag_namespace'] = category
            chunk.metadata['memory_type'] = 'rag_chunk'
            chunk.metadata['is_rag_data'] = True
            chunk.metadata['data_source'] = 'rag_pipeline'
            
            if source_path in file_hash_map:
                chunk.metadata['file_hash'] = file_hash_map[source_path]
            
            result.append(chunk)
        
        return result

    async def add_documents(
        self,
        file_paths: List[str],
        category: str = "default"
    ) -> int:
        """
        添加文档到知识库
        
        流程：
        0. 删除旧的向量数据，根据文件哈希
        1. 加载文档
        2. 分割文档（按规则切分）
        3. 向量化并存储到 Qdrant
        4. 返回分块数量
        
        Args:
            file_paths: 文件路径列表
            category: 分类（作为 RAG 的 namespace）
        
        Returns:
            int: 分块数量
        """
        def calc_file_hash(file_path: str) -> str:
            sha256 = hashlib.sha256()
            with open(file_path, "rb") as f:
                for chunk in iter(lambda: f.read(8192), b""):
                    sha256.update(chunk)
            return sha256.hexdigest()
        
        logger.info(f"添加文档: {len(file_paths)}个文件, category: {category}")

        file_hash_map = {
            path: calc_file_hash(path)
            for path in file_paths
        }

        for file_hash in file_hash_map.values():
            await self.delete_by_file_hash(file_hash=file_hash, category=category)
        
        documents = await asyncio.to_thread(self._load_documents, file_paths)
        
        chunks = await asyncio.to_thread(self._split_documents_by_rules, documents, category, file_hash_map)
        
        await asyncio.to_thread(
            self._vectorstore.add_documents,
            chunks
        )
        
        logger.info(f"文档添加完成: {len(chunks)}个分块")
        return len(chunks)

    async def search(
        self,
        query: str,
        category: str = "default",
        top_k: int = 20,
        only_rag_data: bool = True,
        score_threshold: float = 0.0,
        enable_filtering: bool = True,
        enable_deduplication: bool = False,
        enable_sorting: bool = True
    ) -> List[Dict[str, Any]]:
        """
        统一检索入口
        
        核心架构：
        1. 向量检索：使用 similarity_search_with_relevance_scores
        2. Filter：业务隔离能力（rag_namespace + is_rag_data）
        3. 结果处理 Pipeline：retrieve -> normalize -> score_threshold -> rerank -> 排序 -> top_k
        
        Args:
            query: 查询文本
            category: 分类（作为 RAG 的 namespace）
            top_k: 返回结果数量
            only_rag_data: 是否只返回 RAG 数据
            score_threshold: 相似度阈值
            enable_filtering: 是否启用结果过滤
            enable_deduplication: 是否启用去重
            enable_sorting: 是否启用排序
        
        Returns:
            List[Dict]: 检索结果列表
        """
        logger.info(f"检索: query='{query}', category={category}, top_k={top_k}")
        
        filter_obj = self._build_filter(category, only_rag_data)
        logger.info(f"Filter构建: only_rag_data={only_rag_data}, filter_obj={filter_obj}")
        
        docs_with_scores = await asyncio.to_thread(
            self._vectorstore.similarity_search_with_relevance_scores,
            query,
            k=top_k,
            filter=filter_obj
        )
        
        logger.info(f"向量检索返回: {len(docs_with_scores)} 条原始结果")
        
        results = []
        for doc, similarity in docs_with_scores:
            results.append(self._normalize_result(doc, similarity))
        
        logger.info(f"规范化后结果数: {len(results)}")
        if results:
            logger.info(f"第一条结果similarity: {results[0].get('similarity')}")
            logger.info(f"第一条结果text片段: {results[0].get('text', '')[:100]}...")
            logger.info(f"第一条结果metadata: {results[0].get('metadata')}")
        
        if enable_deduplication:
            results = self._deduplicate_results(results)
        
        if enable_filtering and score_threshold > 0.0:
            results = self._filter_results_by_score(results, score_threshold)
        
        results = await self.rerank(results, query)
        
        if enable_sorting:
            results = self._sort_results_by_score(results)
        
        results = results[:top_k]
        
        logger.info(f"检索完成: {len(results)}个结果")
        return results

    async def delete_by_file_hash(
        self,
        file_hash: str,
        category: str = "default"
    ) -> int:
        """
        根据文件哈希删除向量数据
        
        防御式写法，处理不同版本 Qdrant 返回结构不一致问题
        
        Args:
            file_hash: 文件 SHA-256 哈希值
            category: 分类
        
        Returns:
            int: 删除的向量数量
        """
        logger.info(f"删除向量: file_hash={file_hash}, category={category}")
        
        collection_name = self._connection_manager._collection_name
        
        result = await asyncio.to_thread(
            self._client.delete,
            collection_name=collection_name,
            points_selector=Filter(
                must=[
                    FieldCondition(key="file_hash", match=MatchValue(value=file_hash)),
                    FieldCondition(key="rag_namespace", match=MatchValue(value=category)),
                    FieldCondition(key="memory_type", match=MatchValue(value="rag_chunk")),
                    FieldCondition(key="is_rag_data", match=MatchValue(value=True)),
                    FieldCondition(key="data_source", match=MatchValue(value="rag_pipeline"))
                ]
            )
        )
        
        deleted_count = 0
        
        if hasattr(result, "status") and hasattr(result.status, "deleted_count"):
            deleted_count = result.status.deleted_count
        elif hasattr(result, "deleted_count"):
            deleted_count = result.deleted_count
        else:
            logger.warning("无法获取删除数量，返回 0")
        
        logger.info(f"删除完成: {deleted_count}个向量")
        return deleted_count

    def _make_cache_key(self, category, query, score):
        """生成缓存键"""
        raw = f"{category}:{query}:{score}"
        return "ai_interview:rag:" + hashlib.md5(raw.encode()).hexdigest()
    
    async def get_context(
        self,
        query: str,
        category: str = "default",
        max_chars: int = 2000,
        include_citations: bool = True,
        use_cache: bool = True,
        score_threshold: float = 0.5
    ) -> str:
        """
        获取检索上下文（拼接后的文本）
        
        Args:
            query: 查询文本
            category: 分类（作为 RAG 的 namespace）
            max_chars: 最大字符数
            include_citations: 是否包含引用标记
            use_cache: 是否使用缓存
            score_threshold: 相似度阈值
        
        Returns:
            str: 拼接后的上下文文本
        """
        cache_key = self._make_cache_key(category, query, score_threshold)
        
        if use_cache:
            cached_context = await redis_cache.get(cache_key)
            if cached_context is not None:
                if cached_context == "EMPTY":
                    return ""
                logger.info(f"缓存命中: {cache_key}")
                return cached_context

        logger.info(f"获取上下文: query='{query}', category={category}")
        
        results = await self.search(
            query=query,
            category=category,
            top_k=20,
            score_threshold=score_threshold,
            enable_filtering=True,
            enable_deduplication=False,
            enable_sorting=True
        )
        
        context_parts = []
        total_chars = 0
        
        for i, result in enumerate(results):
            text = result.get('text', '')
            if not text:
                continue
            
            if include_citations:
                source = result.get('metadata', {}).get('source', 'unknown')
                text_with_citation = f"[来源{i+1}: {source}]\n{text}\n"
            else:
                text_with_citation = text
            
            if total_chars + len(text_with_citation) > max_chars:
                remaining_chars = max_chars - total_chars
                if remaining_chars > 0:
                    text_with_citation = text_with_citation[:remaining_chars] + "..."
                    context_parts.append(text_with_citation)
                break
            
            context_parts.append(text_with_citation)
            total_chars += len(text_with_citation)
        
        context = "\n".join(context_parts)
        
        logger.info(f"上下文生成完成: {len(context)}字符")
        
        if use_cache:
            if not context:
                await redis_cache.set(cache_key, "EMPTY", ttl=60)
            else:
                await redis_cache.set(cache_key, context, ttl=600)
                
        return context

    async def hybrid_search(
        self,
        query: str,
        category: str = "default",
        top_k: int = 20,
        only_rag_data: bool = True,
        score_threshold: float = 0.0
    ) -> List[Dict[str, Any]]:
        """
        混合检索（预留接口）
        
        为未来扩展预留接口，当前回退到普通检索
        
        Args:
            query: 查询文本
            category: 分类
            top_k: 返回结果数量
            only_rag_data: 是否只返回 RAG 数据
            score_threshold: 相似度阈值
        
        Returns:
            检索结果列表
        """
        logger.info("hybrid_search: 预留接口，当前回退到普通检索")
        return await self.search(
            query=query,
            category=category,
            top_k=top_k,
            only_rag_data=only_rag_data,
            score_threshold=score_threshold
        )

    async def rerank(
        self,
        results: List[Dict[str, Any]],
        query: str,
        top_k: int = 10
    ) -> List[Dict[str, Any]]:
        """
        使用 sentence-transformers CrossEncoder 进行重排序
        
        Args:
            results: 检索结果列表
            query: 查询文本
            top_k: 返回结果数量
        
        Returns:
            重排序后的结果列表
        """
        logger.info(f"Rerank输入: {len(results)}条结果")
        
        if not results:
            logger.info("Rerank: 无结果，直接返回空")
            return results[:top_k] if top_k else results
        
        pairs = [(query, r["text"]) for r in results]
        logger.info(f"Rerank: 正在调用CrossEncoder预测 {len(pairs)} 个query-doc对")
        
        scores = self._reranker.predict(pairs)
        logger.info(f"Rerank: 预测完成，分数范围: {float(scores.min()):.4f} - {float(scores.max()):.4f}")
        
        for r, score in zip(results, scores):
            # 使用 Sigmoid 函数归一化
            normalized_score = 1 / (1 + math.exp(-score))
            r["similarity"] = float(normalized_score)
        
        results = sorted(results, key=lambda x: x["similarity"], reverse=True)
        
        logger.info(f"Rerank完成: 返回{len(results[:top_k])}条结果，最高分数: {results[0].get('similarity'):.4f}" if results else "Rerank完成: 无结果")
        
        return results[:top_k] if top_k else results

    @classmethod
    def get_instance(cls) -> 'RagService':
        """
        获取 RAG 服务实例
        
        Returns:
            RagService: RAG 服务单例
        """
        if cls._instance is None:
            cls._instance = cls.__new__(cls)
            cls._instance._init()
        return cls._instance
