"""
RAG API控制器

使用新的单例架构，提供RAG相关的REST API接口
所有接口返回统一格式：{code, message, data}
"""
import os
import sys
import asyncio
from typing import Optional
from fastapi import APIRouter, HTTPException
from dotenv import load_dotenv

load_dotenv()

sys.path.append(os.path.join(os.path.dirname(__file__), '..', '..'))

from ai_interviewer.schemas import (
    RagIndexRequest,
    RagDeleteRequest,
    RagContextRequest,
    RagSearchRequest,
    RagSearchResponse,
    RagContextResponse,
    RagIndexResponse,
    RagDeleteResponse
)
from ai_interviewer.services import RagService

router = APIRouter(prefix="/rag", tags=["RAG"])

rag_service = RagService.get_instance()


def merge_snippets_grouped(ranked_items, max_chars=2000, include_citations=True):
    """
    合并检索结果为上下文文本
    
    Args:
        ranked_items: 检索结果列表
        max_chars: 最大字符数
        include_citations: 是否包含引用
    
    Returns:
        str: 合并后的上下文文本
    """
    context_parts = []
    total_chars = 0
    
    for i, item in enumerate(ranked_items):
        text = item.get('text', '')
        if not text:
            continue
        
        if include_citations:
            source = item.get('metadata', {}).get('source', 'unknown')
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
    
    return "\n".join(context_parts)


def get_file_path_from_url(file_url: str) -> str:
    """
    从Java后端的URL获取本地文件路径
    
    Args:
        file_url: Java后端返回的文件URL，格式如 /rag_storage/filename.pdf
    
    Returns:
        str: 本地文件的绝对路径
    
    说明：
        - 如果URL以 /rag_storage/ 开头，则解析为本地路径
        - 否则直接返回原URL
    """
    if file_url.startswith("/rag_storage/"):
        filename = file_url.replace("/rag_storage/", "")
        base_dir = os.path.join(os.path.dirname(__file__), '..', '..', 'backend-java')
        return os.path.join(base_dir, 'rag_storage', filename)
    return file_url


@router.post("/index")
async def index_document(request: RagIndexRequest):
    """
    文档向量化接口
    
    功能：
        1. 从Java后端的URL获取本地文件路径（rag_storage目录）
        2. 使用RagService进行文档向量化
        3. 将向量存储到Qdrant
        4. 返回分块数量
    
    Args:
        request: 向量化请求对象，包含：
            - file_url: 文件URL（/rag_storage/filename.pdf）
            - category: 分类（作为namespace）
            - file_hash: 文件哈希值
    
    Returns:
        dict: 统一格式响应，包含：
            - code: 状态码（1=成功）
            - message: 提示信息
            - data: 包含chunkCount和message
    
    Raises:
        HTTPException: 文件不存在或向量化失败时抛出异常
    
    流程说明：
        1. 解析文件URL获取本地路径（rag_storage目录）
        2. 检查文件是否存在
        3. 调用rag_service.add_documents进行文档加载和分块
        4. 自动进行embedding并存储到Qdrant
        5. 返回分块数量
    """
    try:
        file_path = get_file_path_from_url(request.file_url)
        
        if not os.path.exists(file_path):
            raise HTTPException(status_code=404, detail=f"File not found: {file_path}")
        
        print(f"[RAG API] Indexing document: {file_path}, category: {request.category}")
        
        chunk_count = await rag_service.add_documents(
            file_paths=[file_path],
            category=request.category
        )
        
        print(f"[RAG API] Document indexed successfully: {chunk_count} chunks")
        
        return {
            "code": 1,
            "message": "success",
            "data": {
                "chunkCount": chunk_count,
                "message": f"Document indexed successfully with {chunk_count} chunks"
            }
        }
    except HTTPException:
        raise
    except Exception as e:
        print(f"[RAG API] Index failed: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Indexing failed: {str(e)}")


@router.post("/delete")
async def delete_document(request: RagDeleteRequest):
    """
    删除向量接口
    
    功能：
        1. 按照file_hash删除Qdrant中的向量数据
        2. 删除所有属于该文档的向量块
    
    Args:
        request: 删除请求对象，包含：
            - file_hash: 文件SHA-256哈希值
            - category: 分类（作为namespace）

    
    Returns:
        dict: 统一格式响应，包含：
            - code: 状态码（1=成功）
            - message: 提示信息
            - data: 包含deletedCount和message
    
    Raises:
        HTTPException: 删除失败时抛出异常
    
    流程说明：
        1. 调用rag_service.delete_by_file_hash删除向量
        2. 返回删除的向量数量
    
    注意：
        - 使用file_hash进行精确过滤，修复了之前的bug
        - 只删除符合条件的向量数据
    """
    try:
        print(f"[RAG API] Deleting document with hash: {request.file_hash}, category: {request.category}")
        
        deleted_count = await rag_service.delete_by_file_hash(request.file_hash, request.category)
        
        print(f"[RAG API] Document deleted successfully: {deleted_count} vectors removed")
        
        return {
            "code": 1,
            "message": "success",
            "data": {
                "deletedCount": deleted_count,
                "message": f"Document deleted successfully, {deleted_count} vectors removed"
            }
        }
    except Exception as e:
        print(f"[RAG API] Delete failed: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Deletion failed: {str(e)}")


@router.post("/context")
async def get_context(request: RagContextRequest):
    """
    检索接口（核心）
    
    功能：
        1. 根据查询文本进行向量检索
        2. 使用RagService的高级搜索功能
        3. 将检索结果拼接成上下文文本
        4. 返回拼接后的上下文
    
    Args:
        request: 上下文请求对象，包含：
            - query: 查询文本
            - category: 分类（作为namespace）
    
    Returns:
        dict: 统一格式响应，包含：
            - code: 状态码（1=成功）
            - message: 提示信息
            - data: 包含context、query、category
    
    Raises:
        HTTPException: 检索失败时抛出异常
    
    流程说明：
        1. 调用rag_service.search进行检索
        2. 使用merge_snippets_grouped拼接检索结果
        3. 返回拼接后的上下文（最多2000字符）
    
    检索参数：
        - top_k: 20（返回前20个最相关的结果）
    """
    try:
        print(f"[RAG API] Getting context for query: {request.query}, category: {request.category}")
        
        results = await rag_service.search(
            query=request.query,
            category=request.category,
            top_k=20
        )
        
        context = merge_snippets_grouped(
            ranked_items=results,
            max_chars=2000,
            include_citations=True
        )
        
        print(f"[RAG API] Context retrieved successfully: {len(context)} chars")
        print(context)
        
        return {
            "code": 1,
            "message": "success",
            "data": {
                "context": context,
                "query": request.query,
                "category": request.category
            }
        }
    except Exception as e:
        print(f"[RAG API] Context retrieval failed: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Context retrieval failed: {str(e)}")


@router.post("/search")
async def search(request: RagSearchRequest):
    """
    调试接口（后台用）
    
    功能：
        1. 根据查询文本进行向量检索
        2. 返回原始的检索结果（包含相似度分数）
        3. 用于调试和查看检索效果
    
    Args:
        request: 搜索请求对象，包含：
            - query: 查询文本
            - category: 分类（作为namespace）
            - top_k: 返回结果数量（默认20）
    
    Returns:
        dict: 统一格式响应，包含：
            - code: 状态码（1=成功）
            - message: 提示信息
            - data: 包含docs、query
    
    Raises:
        HTTPException: 搜索失败时抛出异常
    
    流程说明：
        1. 调用rag_service.search进行基础检索
        2. 将检索结果转换为标准格式
        3. 返回原始结果（不进行拼接）
    
    返回结果说明：
        - docs数组中的每个元素包含：
            - content: 文本内容
            - score: 相似度分数（0-1之间）
            - metadata: 完整的元数据信息
    """
    try:
        print(f"[RAG API] Searching for query: {request.query}, category: {request.category}, top_k: {request.top_k}")
        
        results = await rag_service.search(
            query=request.query,
            category=request.category,
            top_k=request.top_k or 20
        )
        
        docs = []
        for result in results:
            docs.append({
                "content": result.get("text", ""),
                "score": result.get("similarity", 0.0),
                "metadata": result.get("metadata", {})
            })
        
        print(f"[RAG API] Search completed: {len(docs)} results")
        
        return {
            "code": 1,
            "message": "success",
            "data": {
                "docs": docs,
                "query": request.query
            }
        }
    except Exception as e:
        print(f"[RAG API] Search failed: {str(e)}")
        raise HTTPException(status_code=500, detail=f"Search failed: {str(e)}")
