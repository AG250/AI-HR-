from pydantic import BaseModel
from typing import List, Dict, Any

class QuestionGenerationRequest(BaseModel):
    """
    生成问题请求体
    """
    session_id: str
    history: List[Dict[str, Any]]

class QuestionGenerationResponse(BaseModel):
    """
    生成问题响应体
    """
    question_id: str
    question: str
    type: str
