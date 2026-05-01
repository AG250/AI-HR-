import os
import uvicorn
from dotenv import load_dotenv
os.environ["HF_ENDPOINT"] = "https://hf-mirror.com"
# 关键：在导入任何其他可能依赖环境变量的模块之前，必须首先加载.env文件。
load_dotenv()

from fastapi import FastAPI

# 导入合并后的控制器
from ai_interviewer.controllers import agent_controller
from ai_interviewer.controllers import rag_controller

# 创建 FastAPI 应用实例
app = FastAPI(
    title="AI Interviewer Agent API",
    description="一个基于单一职责原则重构的、由AI驱动的模拟面试系统。",
    version="2.0.0",
)

# 包含 Agent API 路由
app.include_router(agent_controller.router)
app.include_router(rag_controller.router)


@app.get("/", tags=["Root"], summary="API 健康检查")
async def read_root():
    """
    根路径，用于简单的健康检查。
    """
    return {"message": "Welcome to the AI Interviewer Agent API v2. Visit /docs for API documentation."}

# 为了让应用能够直接运行，我们添加一个 main guard
if __name__ == "__main__":
    # 在启动前，检查必要的环境变量或配置文件
    if not os.path.exists(".env"):
        print("警告：.env 文件未找到。请确保为LLM提供了API密钥。")
        # 你可以在这里创建一个示例 .env 文件
        with open(".env", "w") as f:
            f.write("DEEPSEEK_API_KEY=YOUR_API_KEY_HERE\n")
            f.write("DEEPSEEK_API_BASE=https://api.deepseek.com/v1\n")
        print("已创建示例 .env 文件，请填入你的 API Key。")

    # 使用 uvicorn 启动应用
    # reload=True 会在代码变更时自动重启服务，非常适合开发环境
    uvicorn.run("main:app", host="127.0.0.1", port=8000, reload=True)
