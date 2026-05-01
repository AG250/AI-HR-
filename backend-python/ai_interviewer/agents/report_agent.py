from typing import Dict
from ..tools.interview_tools import generate_pdf_report

class ReportAgent:
    """
    将面试总结转换为PDF报告。
    这是一个示例，展示了Agent如何与外部工具（非LLM）交互。
    【重构】移除对HelloAgents的依赖
    """
    def __init__(self):
        """
        初始化ReportAgent
        这个Agent不直接与LLM交互，因此不需要llm参数
        """
        pass

    async def generate(self, summary_data: Dict, interview_id: str) -> str:
        """
        调用工具生成PDF报告并返回文件路径。
        """
        print(f"--- [Agent] ReportAgent: Generating PDF report for interview {interview_id} ---")
        file_path = generate_pdf_report(summary_data, interview_id)
        return file_path
