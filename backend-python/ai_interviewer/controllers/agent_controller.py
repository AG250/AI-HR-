from fastapi import APIRouter
from ai_interviewer.services.agent_service import agent_service

# 导入所有相关的 schemas
from ai_interviewer.schemas.resume_schemas import ResumeAnalysisRequest, ResumeAnalysisResponse
from ai_interviewer.schemas.interview_plan_schemas import InterviewPlanRequest, InterviewPlanResponse
from ai_interviewer.schemas.question_schemas import QuestionGenerationRequest, QuestionGenerationResponse
from ai_interviewer.schemas.evaluation_schemas import EvaluationRequest, EvaluationResponse
from ai_interviewer.schemas.followup_schemas import FollowupRequest, FollowupResponse
from ai_interviewer.schemas.summary_schemas import SummaryRequest, SummaryResponse

# 创建一个统一的路由器，并设置 API 前缀和标签
router = APIRouter(
    prefix="/agent",
    tags=["Agent API"],
)

@router.post("/resume/analyze", response_model=ResumeAnalysisResponse)
async def analyze_resume(request: ResumeAnalysisRequest):
    """
    接收简历文本，返回分析结果。
    """
    return await agent_service.analyze_resume(request)

@router.post("/interview/plan", response_model=InterviewPlanResponse)
async def plan_interview(request: InterviewPlanRequest):
    """
    根据简历分析结果和职位要求，生成面试计划。
    """
    return await agent_service.plan_interview(request)

@router.post("/question/generate", response_model=QuestionGenerationResponse)
async def generate_question(request: QuestionGenerationRequest):
    """
    根据会话历史，动态生成下一个问题。
    """
    return await agent_service.generate_question(request)

@router.post("/answer/evaluate", response_model=EvaluationResponse)
async def evaluate_answer(request: EvaluationRequest):
    """
    评估候选人的回答。
    """
    return await agent_service.evaluate_answer(request)

@router.post("/followup/generate", response_model=FollowupResponse)
async def generate_followup(request: FollowupRequest):
    """
    根据前一个问题、回答和评估，生成追问。
    """
    return await agent_service.generate_followup(request)

@router.post("/interview/summarize", response_model=SummaryResponse)
async def summarize_interview(request: SummaryRequest):
    """
    对整个面试过程进行总结。
    """
    return await agent_service.summarize_interview(request)
