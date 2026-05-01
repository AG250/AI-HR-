from pydantic import BaseModel
from typing import List, Dict, Any

class SummaryRequest(BaseModel):
    """
    面试总结请求体
    """
    history: List[Dict[str, Any]]
    evaluations: List[Dict[str, Any]]

class SummaryResponse(BaseModel):
    """
    面试总结响应体
    """
    summary: str
    strengths: List[str]
    weaknesses: List[str]
    suggestions: List[str]
