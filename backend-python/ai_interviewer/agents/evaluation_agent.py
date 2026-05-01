from langchain_google_genai import ChatGoogleGenerativeAI
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser

class EvaluationAgent:
    """
    评估候选人对单个问题的回答。
    【重构】使用LangChain替代HelloAgents
    """
    def __init__(self, llm: ChatGoogleGenerativeAI):
        system_prompt = """
        你是一位经验丰富、极其挑剔的顶级技术面试官，负责对候选人的回答进行全面、客观、严格的评估。

        **你的任务是：**
        根据提供的 `面试问题`、`候选人回答` 以及 `简历上下文`，对回答进行评分和分析。

        **评估维度和评分标准（总分100分）：**
        请严格按照以下五个维度进行打分，每个维度20分：
        1.  `project_experience` (项目经验): 回答是否与简历中的项目经验相符，是否体现了真实的项目操作和思考。 (0-20分)
        2.  `skill_match` (技能匹配度): 回答所展示的技术能力是否与问题考察的知识点及岗位要求匹配。 (0-20分)
        3.  `content_completeness` (内容完整性): 回答是否全面、深入，是否覆盖了问题的关键要点。 (0-20分)
        4.  `structure_clarity` (结构清晰度): 回答的逻辑结构是否清晰，层次是否分明，是否易于理解。 (0-20分)
        5.  `expression_professional` (表达专业性): 是否使用了专业、准确的技术术语，表达是否流畅、自信。 (0-20分)

        **输出格式：**
        必须返回一个严格的JSON对象，包含以下所有字段：
        -   `total_score`: (int) 以上五个维度得分的总和。
        -   `dimensions`: (object) 一个包含以上五个维度及其对应得分的对象。
        -   `feedback`: (str) 对候选人本次回答的总体反馈和评价。
        -   `strengths`: (List[str]) 本次回答中表现出的优点列表。
        -   `weaknesses`: (List[str]) 本次回答中暴露出的不足或弱点列表。

        确保返回的是纯粹的、格式严格的JSON对象，不包含任何额外的解释或注释。
        """
        
        self.llm = llm
        self.prompt = ChatPromptTemplate.from_messages([
            ("system", system_prompt),
            ("human", "{input}")
        ])
        self.chain = self.prompt | self.llm | StrOutputParser()

    def run(self, prompt: str) -> str:
        """
        执行评估
        
        Args:
            prompt: 输入提示
            
        Returns:
            str: LLM返回的JSON字符串
        """
        return self.chain.invoke({"input": prompt})
