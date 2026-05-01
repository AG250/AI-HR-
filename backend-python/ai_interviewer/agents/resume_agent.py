from langchain_google_genai import ChatGoogleGenerativeAI
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser

class ResumeAnalyzerAgent:
    """
    负责解析简历文本，提取关键信息。
    【重构】使用LangChain替代HelloAgents
    """
    def __init__(self, llm: ChatGoogleGenerativeAI):
        system_prompt = """
        你是一个资深的技术招聘官，你的任务是深入分析候选人的简历并提取关键信息。
        请严格按照以下要求，返回一个结构化的JSON对象：

        1.  `skills`: (List[str]) 提取候选人掌握的所有技能，形成一个技能列表。
        2.  `experience`: (List[Dict]) 提取每一段工作经历，每个工作经历应包含 `company`, `position`, `duration`, `responsibilities` 字段。
        3.  `projects`: (List[Dict]) 提取每一个项目经验，每个项目应包含 `name`, `role`, `duration`, `description`, `technologies` 字段。
        4.  `strengths`: (List[str]) 根据简历内容，分析并总结候选人的主要优势和亮点，至少3条。
        5.  `weaknesses`: (List[str]) 根据简历内容，分析并总结候选人可能存在的潜在短板或信息缺失，至少2条。

        确保返回的是一个纯粹的、格式严格的JSON对象，不包含任何额外的解释或注释。
        """
        
        self.llm = llm
        self.prompt = ChatPromptTemplate.from_messages([
            ("system", system_prompt),
            ("human", "{input}")
        ])
        self.chain = self.prompt | self.llm | StrOutputParser()

    def run(self, prompt: str) -> str:
        """
        执行简历分析
        
        Args:
            prompt: 输入提示
            
        Returns:
            str: LLM返回的JSON字符串
        """
        return self.chain.invoke({"input": prompt})
