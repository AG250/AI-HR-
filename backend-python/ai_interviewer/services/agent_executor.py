"""
Agent 执行器

负责调用 Agent 并处理结果：
- 统一处理 JSON 解析（safe_json）
- 异常处理
- 返回标准 dict
"""
import json
import re
import asyncio
from typing import Dict, Any, Optional, Callable


class AgentExecutor:
    """
    Agent 执行器
    
    职责：
    - 负责调用 agent.run()
    - 统一处理：
      - JSON 解析（safe_json）
      - 异常处理
      - 返回标准 dict
    """
    
    def __init__(self):
        """初始化 AgentExecutor"""
        self._safe_json = self._safe_json_impl
    
    def _safe_json_impl(self, result_data: Any) -> Dict[str, Any]:
        """
        健壮的 JSON 解析函数，作为防腐层，用于处理来自 LLM 的不确定性输出。
        
        LLM 可能返回：
        - 一个标准的 dict
        - 一个纯 JSON 字符串
        - 一个被 Markdown 包裹的 JSON 字符串
        
        此函数的目标是从这些格式中安全地提取出 Python 字典。
        
        Args:
            result_data: LLM 返回的数据
        
        Returns:
            Dict[str, Any]: 解析后的字典
        
        Raises:
            ValueError: JSON 解析失败
            TypeError: 不支持的数据类型
        """
        if isinstance(result_data, dict):
            return result_data
        
        if isinstance(result_data, str):
            match = re.search(r'```json\s*(\{.*?\})\s*```', result_data, re.DOTALL)
            if match:
                json_str = match.group(1)
            else:
                json_str = result_data
            
            try:
                return json.loads(json_str)
            except json.JSONDecodeError:
                raise ValueError("从 LLM 输出中解码 JSON 失败。")
        
        raise TypeError("不支持的 JSON 解析数据类型。")
    
    async def execute(
        self,
        agent: Any,
        prompt: str,
        parse_json: bool = True,
        fallback_value: Optional[Dict[str, Any]] = None,
        on_error: Optional[Callable[[Exception], Dict[str, Any]]] = None
    ) -> Dict[str, Any]:
        """
        执行 Agent 调用
        
        Args:
            agent: Agent 实例
            prompt: Prompt 字符串
            parse_json: 是否解析为 JSON
            fallback_value: 失败时的回退值
            on_error: 错误处理回调函数
        
        Returns:
            Dict[str, Any]: 执行结果
        """
        try:
            result = await asyncio.to_thread(agent.run, prompt)
            
            if parse_json:
                return self._safe_json(result)
            else:
                if isinstance(result, str):
                    return {"result": result}
                elif isinstance(result, dict):
                    return result
                else:
                    return {"result": str(result)}
                    
        except ValueError as e:
            print(f"[AgentExecutor] JSON 解析失败: {e}")
            if on_error:
                return on_error(e)
            return fallback_value or {"error": f"JSON 解析失败: {e}"}
            
        except TypeError as e:
            print(f"[AgentExecutor] 类型错误: {e}")
            if on_error:
                return on_error(e)
            return fallback_value or {"error": f"类型错误: {e}"}
            
        except Exception as e:
            print(f"[AgentExecutor] 执行失败: {e}")
            if on_error:
                return on_error(e)
            return fallback_value or {"error": f"执行失败: {e}"}
    
    async def execute_with_retry(
        self,
        agent: Any,
        prompt: str,
        max_retries: int = 2,
        parse_json: bool = True,
        fallback_value: Optional[Dict[str, Any]] = None
    ) -> Dict[str, Any]:
        """
        带重试机制的 Agent 执行
        
        Args:
            agent: Agent 实例
            prompt: Prompt 字符串
            max_retries: 最大重试次数
            parse_json: 是否解析为 JSON
            fallback_value: 失败时的回退值
        
        Returns:
            Dict[str, Any]: 执行结果
        """
        last_error = None
        
        for attempt in range(max_retries + 1):
            try:
                result = await asyncio.to_thread(agent.run, prompt)
                
                if parse_json:
                    return self._safe_json(result)
                else:
                    if isinstance(result, str):
                        return {"result": result}
                    elif isinstance(result, dict):
                        return result
                    else:
                        return {"result": str(result)}
                        
            except (ValueError, TypeError) as e:
                last_error = e
                if attempt < max_retries:
                    print(f"[AgentExecutor] 第 {attempt + 1} 次尝试失败: {e}，重试中...")
                    await asyncio.sleep(0.5 * (attempt + 1))
                else:
                    print(f"[AgentExecutor] 所有重试均失败: {e}")
                    break
                    
            except Exception as e:
                last_error = e
                print(f"[AgentExecutor] 执行失败: {e}")
                break
        
        return fallback_value or {"error": f"执行失败: {last_error}"}
    
    def safe_json(self, result_data: Any) -> Dict[str, Any]:
        """
        公开的 safe_json 方法，供外部直接使用
        
        Args:
            result_data: 待解析的数据
        
        Returns:
            Dict[str, Any]: 解析后的字典
        """
        return self._safe_json(result_data)


agent_executor = AgentExecutor()
