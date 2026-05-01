"""
RAG模块的数据模型定义

定义所有请求和响应的数据结构
"""
from pydantic import BaseModel
from typing import Optional, List


class RagIndexRequest(BaseModel):
    """
    文档向量化请求模型
    
    Attributes:
        file_url: 文件存储URL
        category: 分类（作为RAG的namespace）
        file_hash: 文件SHA-256哈希值
    """
    file_url: str
    category: str
    file_hash: str


class RagDeleteRequest(BaseModel):
    """
    删除向量请求模型
    
    Attributes:
        file_hash: 文件SHA-256哈希值
        category: 分类（作为RAG的namespace）
    """
    file_hash: str
    category: str


class RagContextRequest(BaseModel):
    """
    获取上下文请求模型
    
    Attributes:
        query: 查询文本
        category: 分类（作为RAG的namespace）
    """
    query: str
    category: str


class RagSearchRequest(BaseModel):
    """
    RAG搜索请求模型
    
    Attributes:
        query: 查询文本
        category: 分类（作为RAG的namespace）
        top_k: 返回结果数量，默认20
    """
    query: str
    category: str
    top_k: Optional[int] = 20


class RagSearchResult(BaseModel):
    """
    RAG搜索结果模型
    
    Attributes:
        content: 文本内容
        score: 相似度分数
        metadata: 元数据信息
    """
    content: str
    score: float
    metadata: dict


class RagSearchResponse(BaseModel):
    """
    RAG搜索响应模型
    
    Attributes:
        docs: 搜索结果列表
        query: 查询文本
    """
    docs: List[RagSearchResult]
    query: str


class RagContextResponse(BaseModel):
    """
    RAG上下文响应模型
    
    Attributes:
        context: 拼接后的上下文文本
        query: 查询文本
        category: 分类
    """
    context: str
    query: str
    category: str


class RagIndexResponse(BaseModel):
    """
    RAG向量化响应模型
    
    Attributes:
        chunkCount: 分块数量
        message: 提示信息
    """
    chunkCount: int
    message: str


class RagDeleteResponse(BaseModel):
    """
    RAG删除响应模型
    
    Attributes:
        deletedCount: 删除的向量数量
        message: 提示信息
    """
    deletedCount: int
    message: str
