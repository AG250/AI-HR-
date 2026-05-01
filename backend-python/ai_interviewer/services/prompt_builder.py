"""
Prompt 构建器

负责构建标准化的 Prompt，支持：
- 统一输出格式
- RAG context 注入
- 灵活的模板配置
"""
import json
from typing import Optional, Dict, Any


class PromptBuilder:
    """
    Prompt 构建器
    
    职责：
    - 只负责构建 Prompt
    - 支持 RAG context 注入
    - 统一输出格式
    """
    
    def __init__(self, default_output_format: str = "json"):
        """
        初始化 PromptBuilder
        
        Args:
            default_output_format: 默认输出格式（json/text）
        """
        self.default_output_format = default_output_format
    
    def build(
        self,
        task: str,
        data: Dict[str, Any],
        rag_context: Optional[str] = None,
        output_format: Optional[str] = None,
        custom_instructions: Optional[str] = None
    ) -> str:
        """
        构建标准化的 Prompt
        
        Args:
            task: 任务描述
            data: 用户数据字典
            rag_context: RAG 检索到的背景知识（可选）
            output_format: 输出格式（可选，默认使用 default_output_format）
            custom_instructions: 自定义指令（可选）
        
        Returns:
            str: 构建好的 prompt
        """
        output_format = output_format or self.default_output_format
        prompt_parts = []
        
        prompt_parts.append(f"任务：{task}")
        
        if rag_context:
            prompt_parts.append(f"""
【背景知识（RAG）】
{rag_context}
""")
        
        prompt_parts.append(f"""
【用户数据】
{json.dumps(data, ensure_ascii=False, indent=2)}
""")
        
        if custom_instructions:
            prompt_parts.append(f"""
【额外要求】
{custom_instructions}
""")
        
        if output_format == "json":
            prompt_parts.append("必须返回一个严格的、纯粹的 JSON 格式结果。不要解释，不要添加任何 markdown 标记或多余的文本。")
        else:
            prompt_parts.append("请直接返回结果，不要添加任何 markdown 标记或多余的文本。")
        
        return "\n".join(prompt_parts)
    
    def build_with_examples(
        self,
        task: str,
        data: Dict[str, Any],
        examples: list[Dict[str, Any]],
        rag_context: Optional[str] = None,
        output_format: Optional[str] = None
    ) -> str:
        """
        构建包含示例的 Prompt（Few-shot Learning）
        
        Args:
            task: 任务描述
            data: 用户数据字典
            examples: 示例列表
            rag_context: RAG 检索到的背景知识（可选）
            output_format: 输出格式（可选）
        
        Returns:
            str: 构建好的 prompt
        """
        output_format = output_format or self.default_output_format
        prompt_parts = []
        
        prompt_parts.append(f"任务：{task}")
        
        if rag_context:
            prompt_parts.append(f"""
【背景知识（RAG）】
{rag_context}
""")
        
        prompt_parts.append("""
【示例】
""")
        
        for i, example in enumerate(examples, 1):
            prompt_parts.append(f"""
示例 {i}：
输入：{json.dumps(example.get('input', {}), ensure_ascii=False)}
输出：{json.dumps(example.get('output', {}), ensure_ascii=False)}
""")
        
        prompt_parts.append(f"""
【当前任务】
输入：{json.dumps(data, ensure_ascii=False, indent=2)}
""")
        
        if output_format == "json":
            prompt_parts.append("必须返回一个严格的、纯粹的 JSON 格式结果。不要解释，不要添加任何 markdown 标记或多余的文本。")
        else:
            prompt_parts.append("请直接返回结果，不要添加任何 markdown 标记或多余的文本。")
        
        return "\n".join(prompt_parts)
    
    def build_chain_of_thought(
        self,
        task: str,
        data: Dict[str, Any],
        rag_context: Optional[str] = None,
        output_format: Optional[str] = None
    ) -> str:
        """
        构建链式思维 Prompt（Chain-of-Thought）
        
        Args:
            task: 任务描述
            data: 用户数据字典
            rag_context: RAG 检索到的背景知识（可选）
            output_format: 输出格式（可选）
        
        Returns:
            str: 构建好的 prompt
        """
        output_format = output_format or self.default_output_format
        prompt_parts = []
        
        prompt_parts.append(f"任务：{task}")
        
        if rag_context:
            prompt_parts.append(f"""
【背景知识（RAG）】
{rag_context}
""")
        
        prompt_parts.append(f"""
【用户数据】
{json.dumps(data, ensure_ascii=False, indent=2)}

【要求】
请按照以下步骤思考：
1. 分析用户需求和背景
2. 逐步推理每个关键点
3. 得出最终结论

""")
        
        if output_format == "json":
            prompt_parts.append("最终必须返回一个严格的、纯粹的 JSON 格式结果。不要解释，不要添加任何 markdown 标记或多余的文本。")
        else:
            prompt_parts.append("请直接返回最终结果，不要添加任何 markdown 标记或多余的文本。")
        
        return "\n".join(prompt_parts)


prompt_builder = PromptBuilder()
