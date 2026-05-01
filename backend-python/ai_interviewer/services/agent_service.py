"""
Agent 服务层（编排层）

负责任务编排（流程控制），使用三层架构：
- PromptBuilder: 构建 Prompt
- AgentExecutor: 执行 Agent 调用
- RagService: RAG 检索服务
"""
from typing import Optional
import os
from langchain_google_genai import ChatGoogleGenerativeAI
from ai_interviewer.agents.resume_agent import ResumeAnalyzerAgent
from ai_interviewer.agents.question_agent import QuestionGeneratorAgent
from ai_interviewer.agents.evaluation_agent import EvaluationAgent
from ai_interviewer.agents.followup_agent import FollowupAgent
from ai_interviewer.agents.summary_agent import SummaryAgent

from ai_interviewer.schemas.resume_schemas import ResumeAnalysisRequest, ResumeAnalysisResponse
from ai_interviewer.schemas.interview_plan_schemas import InterviewPlanRequest, InterviewPlanResponse, Question
from ai_interviewer.schemas.question_schemas import QuestionGenerationRequest, QuestionGenerationResponse
from ai_interviewer.schemas.evaluation_schemas import EvaluationRequest, EvaluationResponse, EvaluationDimensions
from ai_interviewer.schemas.followup_schemas import FollowupRequest, FollowupResponse
from ai_interviewer.schemas.summary_schemas import SummaryRequest, SummaryResponse

from ai_interviewer.services.rag_service import RagService
from ai_interviewer.services.prompt_builder import PromptBuilder
from ai_interviewer.services.agent_executor import AgentExecutor

INTERVIEW_QUESTIONS = "interview_questions"
INTERVIEW_QA = "interview_qa"
BEST_PRACTICES = "best_practices"
JAVA_BACKEND = "java_backend"
INTERVIEW = "interview"


class AgentService:
    """
    Agent 服务层（编排层）
    
    职责：
    - 只负责任务编排（流程控制）
    - 不再直接处理 JSON parsing
    - 不直接拼 Prompt
    
    架构：
    - PromptBuilder: 构建 Prompt
    - AgentExecutor: 执行 Agent 调用
    - RagService: RAG 检索服务
    """
    def __init__(self):
        """初始化服务，加载所有需要的 Agent 实例。"""
        self.llm = ChatGoogleGenerativeAI(
            model=os.getenv("GEMINI_MODEL", "gemini-2.0-flash"),
            google_api_key=os.getenv("GEMINI_API_KEY"),
            temperature=float(os.getenv("GEMINI_TEMPERATURE", "0.7"))
        )
        
        self.rag_service = RagService.get_instance()
        self.prompt_builder = PromptBuilder()
        self.agent_executor = AgentExecutor()
        
        self.resume_analyzer = ResumeAnalyzerAgent(llm=self.llm)
        self.question_generator = QuestionGeneratorAgent(llm=self.llm)
        self.evaluation_agent = EvaluationAgent(llm=self.llm)
        self.followup_agent = FollowupAgent(llm=self.llm)
        self.summary_agent = SummaryAgent(llm=self.llm)

    async def _get_rag_context(
        self,
        query: str,
        category: str,
        max_chars: int = 2000,
        use_cache: bool = True,
        score_threshold: float = 0.5
    ) -> str:
        """
        获取 RAG 上下文（带缓存和截断）
        
        Args:
            query: 查询文本
            category: RAG 分类
            max_chars: 最大字符数（用于截断）
            use_cache: 是否使用缓存
            score_threshold: 相似度阈值
        
        Returns:
            str: RAG 上下文文本
        """
        context = await self.rag_service.get_context(
            query=query,
            category=category,
            max_chars=max_chars,
            include_citations=True,
            use_cache=use_cache,
            score_threshold=score_threshold
        )
        # --- 修改点：如果 get_context 返回 None，则设为空字符串 ---
        if context is None:
            return ""
        
        if len(context) > max_chars:
            print(context)
            print(f"[AgentService] 上下文过长，从 {len(context)} 截断到 {max_chars} 字符")
            context = context[:max_chars]
        
        return context

    async def analyze_resume(self, request: ResumeAnalysisRequest) -> ResumeAnalysisResponse:
        """处理简历分析请求"""
        prompt = self.prompt_builder.build(
            task="分析候选人简历",
            data={"resume_text": request.resume_text}
        )
        
        result_dict = await self.agent_executor.execute(
            agent=self.resume_analyzer,
            prompt=prompt,
            parse_json=True,
            fallback_value={
                "skills": [],
                "experience": [],
                "projects": [],
                "strengths": [],
                "weaknesses": ["简历分析失败"]
            }
        )
        
        return ResumeAnalysisResponse(**result_dict)

    async def plan_interview(self, request: InterviewPlanRequest) -> InterviewPlanResponse:
        """处理生成面试计划的请求"""
        rag_context = await self._get_rag_context(
            query=f"{request.position} 面试题 {request.difficulty}",
            category=INTERVIEW,
            max_chars=2000,
            use_cache=True,
            score_threshold=0.5
        )
        
        prompt = self.prompt_builder.build(
            task="生成面试计划",
            data={
                "position": request.position,
                "difficulty": request.difficulty,
                "question_count": request.question_count,
                "resume_analysis": request.resume_analysis
            },
            rag_context=rag_context
        )
        
        result_dict = await self.agent_executor.execute(
            agent=self.question_generator,
            prompt=prompt,
            parse_json=True,
            fallback_value={
                "questions": [
                    {
                        "id": "fallback-q1",
                        "question": "请先做个自我介绍吧。",
                        "type": "comprehensive",
                        "knowledge": "General"
                    }
                ]
            }
        )
        
        if "questions" not in result_dict or not isinstance(result_dict["questions"], list):
            return InterviewPlanResponse(questions=[
                Question(id="fallback-q1", question="请先做个自我介绍吧。", type="comprehensive", knowledge="General")
            ])
        
        questions = result_dict["questions"]
        print(f"[AgentService] 生成的面试问题：{questions}")
        for q in questions:
            if not all(key in q for key in ["id", "question", "type", "knowledge"]):
                return InterviewPlanResponse(questions=[
                    Question(id="fallback-q1", question="请先做个自我介绍吧。", type="comprehensive", knowledge="General")
                ])
        
        return InterviewPlanResponse(questions=questions)

    async def generate_question(self, request: QuestionGenerationRequest) -> QuestionGenerationResponse:
        """处理动态生成补充问题的请求"""
        prompt = self.prompt_builder.build(
            task="生成新的技术问题",
            data={
                "session_id": request.session_id,
                "history": request.history
            }
        )
        
        result_dict = await self.agent_executor.execute(
            agent=self.question_generator,
            prompt=prompt,
            parse_json=True,
            fallback_value={
                "questions": [
                    {
                        "id": "fallback-q1",
                        "question": "在你的项目中，你遇到的最大的技术挑战是什么？你是如何解决的？",
                        "type": "comprehensive"
                    }
                ]
            }
        )
        
        if result_dict.get("questions"):
            new_question = result_dict["questions"][0]
            return QuestionGenerationResponse(
                question_id=new_question.get("id", "supp-q1"),
                question=new_question.get("question", ""),
                type=new_question.get("type", "technical")
            )
        
        return QuestionGenerationResponse(
            question_id="fallback-q1",
            question="在你的项目中，你遇到的最大的技术挑战是什么？你是如何解决的？",
            type="comprehensive"
        )

    async def evaluate_answer(self, request: EvaluationRequest) -> EvaluationResponse:
        """处理评估候选人回答的请求"""
        rag_context = await self._get_rag_context(
            query=request.question,
            category=INTERVIEW,
            max_chars=2000,
            use_cache=True,
            score_threshold=0.5
        )
        
        prompt = self.prompt_builder.build(
            task="评估候选人回答",
            data={
                "question": request.question,
                "answer": request.answer,
                "resume_context": request.resume_context
            },
            rag_context=rag_context
        )
        
        result_dict = await self.agent_executor.execute(
            agent=self.evaluation_agent,
            prompt=prompt,
            parse_json=True,
            fallback_value={
                "total_score": 60,
                "dimensions": {
                    "project_experience": 12,
                    "skill_match": 12,
                    "content_completeness": 12,
                    "structure_clarity": 12,
                    "expression_professional": 12
                },
                "feedback": "AI评估失败，返回默认评分。",
                "strengths": [],
                "weaknesses": ["AI评估解析失败"]
            }
        )
        
        return EvaluationResponse(**result_dict)

    async def generate_followup(self, request: FollowupRequest) -> FollowupResponse:
        """处理生成追问问题的请求"""
        rag_context = await self._get_rag_context(
            query=f"{request.question} {request.answer}",
            category=INTERVIEW,
            max_chars=2000,
            use_cache=True,
            score_threshold=0.5
        )
        
        prompt = self.prompt_builder.build(
            task="生成追问问题",
            data={
                "question": request.question,
                "answer": request.answer,
                "evaluation": request.evaluation
            },
            rag_context=rag_context
        )
        
        result_dict = await self.agent_executor.execute(
            agent=self.followup_agent,
            prompt=prompt,
            parse_json=True,
            fallback_value={"followup_question": ""}
        )
        
        question = result_dict.get("followup_question", "")
        return FollowupResponse(followup_question=question or "")

    async def summarize_interview(self, request: SummaryRequest) -> SummaryResponse:
        """处理生成面试总结的请求"""
        prompt = self.prompt_builder.build(
            task="生成面试总结",
            data={
                "history": request.history,
                "evaluations": request.evaluations
            }
        )
        
        result_dict = await self.agent_executor.execute(
            agent=self.summary_agent,
            prompt=prompt,
            parse_json=True,
            fallback_value={
                "summary": "AI总结生成失败。",
                "strengths": [],
                "weaknesses": [],
                "suggestions": ["请检查面试记录并重试。"]
            }
        )
        
        return SummaryResponse(**result_dict)


agent_service = AgentService()
