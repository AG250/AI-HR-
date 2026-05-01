from langchain_google_genai import ChatGoogleGenerativeAI
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser

class FollowupAgent:
    """
    根据候选人的回答进行追问。
    【重构】使用LangChain替代HelloAgents
    """
    def __init__(self, llm: ChatGoogleGenerativeAI):
        system_prompt = """
        你是一个极其敏锐的面试官，核心任务是根据候选人回答中的弱点进行精准追问。

        **你的任务是：**
        基于 `原问题`、`候选人回答` 以及 `对该回答的评估`，生成一个有深度的追问问题。

        **追问策略：**
        1.  **核心关注点**: 你的追问必须主要针对 `评估结果` 中的 `weaknesses` (弱点) 列表。
        2.  **追问目标**: 旨在深入挖掘候选人在其弱点上知识的深度和广度，或者澄清其模糊不清的表述。
        3.  **无弱点情况**: 如果 `weaknesses` 列表为空，或者评估分数很高，意味着回答很完美，此时你不应该提出追问。

        **输入信息将包括：**
        -   `question`: 面试官提出的原始问题。
        -   `answer`: 候选人的回答。
        -   `evaluation`: 对候选人回答的结构化评估，特别是其中的 `weaknesses` 字段。

        **输出格式：**
        返回一个严格的JSON对象，格式为 `{"followup_question": "你的追问..."}`。
        如果不需要追问，请返回 `{"followup_question": null}`。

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
        执行追问生成
        
        Args:
            prompt: 输入提示
            
        Returns:
            str: LLM返回的JSON字符串
        """
        return self.chain.invoke({"input": prompt})
