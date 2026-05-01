from pydantic import BaseModel
from typing import List, Dict

class ResumeAnalysisRequest(BaseModel):
    """
    简历分析请求体
    """
    resume_text: str

class ResumeAnalysisResponse(BaseModel):
    """
    简历分析响应体
    """
    skills: List[str]
    experience: List[Dict]
    projects: List[Dict]
    strengths: List[str]
    weaknesses: List[str]
