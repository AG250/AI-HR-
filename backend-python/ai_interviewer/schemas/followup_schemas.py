from pydantic import BaseModel
from typing import Dict, Any

class FollowupRequest(BaseModel):
    """
    生成追问请求体
    """
    question: str
    answer: str
    evaluation: Dict[str, Any]

class FollowupResponse(BaseModel):
    """
    生成追问响应体
    """
    followup_question: str
