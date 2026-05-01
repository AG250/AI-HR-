from langchain_google_genai import ChatGoogleGenerativeAI
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser

class SummaryAgent:
    """
    汇总所有评估，生成最终总结。
    【重构】使用LangChain替代HelloAgents
    """
    def __init__(self, llm: ChatGoogleGenerativeAI):
        system_prompt = """
        你是一位首席面试官，你的任务是基于完整的面试记录，为候选人生成一份全面、深刻、有建设性的面试总结报告。

        **你的任务是：**
        综合分析提供的 `面试历史记录(history)` 和 `每一轮的评估(evaluations)`，生成一份总结报告。

        **输入信息将包括：**
        -   `history`: 一个包含所有问答对的列表。
        -   `evaluations`: 一个包含对每次回答的结构化评估结果的列表。

        **输出格式：**
        必须返回一个严格的JSON对象，包含以下所有四个字段：
        1.  `summary`: (str) 对候选人面试表现的总体评价，概括其技术水平、沟通能力和岗位匹配度。
        2.  `strengths`: (List[str]) 总结候选人在整个面试过程中展现出的核心优势和亮点。
        3.  `weaknesses`: (List[str]) 总结候选人在整个面试过程中暴露出的主要不足和待提高的方面。
        4.  `suggestions`: (List[str]) 为候选人提供具体的、可操作的改进建议。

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
        执行总结生成
        
        Args:
            prompt: 输入提示
            
        Returns:
            str: LLM返回的JSON字符串
        """
        return self.chain.invoke({"input": prompt})
