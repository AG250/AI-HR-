from pydantic import BaseModel
from typing import List, Dict, Any

class InterviewPlanRequest(BaseModel):
    """
    生成面试计划请求体
    """
    resume_analysis: Dict[str, Any]
    position: str
    difficulty: str
    question_count: int

class Question(BaseModel):
    """
    面试问题模型
    """
    id: str
    question: str
    type: str
    knowledge: str

class InterviewPlanResponse(BaseModel):
    """
    生成面试计划响应体
    """
    questions: List[Question]
