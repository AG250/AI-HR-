from pydantic import BaseModel
from typing import List, Dict, Any

class EvaluationRequest(BaseModel):
    """
    评估回答请求体
    """
    question: str
    answer: str
    resume_context: Dict[str, Any]

class EvaluationDimensions(BaseModel):
    """
    评估维度模型
    """
    project_experience: int
    skill_match: int
    content_completeness: int
    structure_clarity: int
    expression_professional: int

class EvaluationResponse(BaseModel):
    """
    评估回答响应体
    """
    total_score: int
    dimensions: EvaluationDimensions
    feedback: str
    strengths: List[str]
    weaknesses: List[str]
