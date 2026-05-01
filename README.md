# AI HR 智能面试系统

基于 AI Agent 的智能面试系统，实现自动化简历分析、面试提问、实时评估和报告生成。

## 系统架构

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Frontend      │     │  Backend Java   │     │  Backend Python │
│   (Vue 3 + TS)  │────▶│  (Spring Boot)   │────▶│  (FastAPI + AI) │
└─────────────────┘     └─────────────────┘     └─────────────────┘
                               │                        │
                               ▼                        ▼
                        ┌─────────────────┐     ┌─────────────────┐
                        │  MySQL + Redis  │     │  Qdrant + Redis │
                        └─────────────────┘     └─────────────────┘
```

## 技术栈

### 前端

- **框架**: Vue 3 + TypeScript
- **构建工具**: Vite
- **状态管理**: Pinia
- **路由**: Vue Router
- **图表**: ECharts
- **网络**: Axios

### 后端 Java

- **框架**: Spring Boot 3.3.0
- **数据库**: MySQL
- **ORM**: MyBatis
- **缓存**: Redis
- **认证**: JWT

### 后端 Python

- **框架**: FastAPI
- **AI 框架**: LangChain + OpenAI
- **向量数据库**: Qdrant
- **缓存**: Redis

## 功能特性

### 简历管理

- 简历上传与解析
- 简历列表展示
- 简历详情查看

### 智能面试

- AI 自动生成面试问题
- 实时对话式面试
- 追问功能
- 面试评估与评分

### 面试报告

- 综合能力雷达图
- 评分分布统计
- 面试详情回顾
- 报告导出

### 知识库管理

- 知识库创建与维护
- 文档上传与管理
- RAG 问答功能

## 快速开始

### 环境要求

- JDK 21+
- Python 3.11+
- Node.js 18+
- MySQL 8.0+
- Redis 7.0+
- Qdrant (可选)

### 启动方式

#### Windows 一键启动

```bash
# 项目根目录下双击运行
start_all.bat
```

或分别启动各服务：

```bash
# 1. 启动 MySQL 和 Redis

# 2. 启动后端 Java
cd backend-java
mvn spring-boot:run

# 3. 启动后端 Python
cd backend-python
uvicorn main:app --reload

# 4. 启动前端
cd frontend
npm install
npm run dev
```

### 访问地址

- 前端: <http://localhost:5173>
- 后端 Java API: <http://localhost:8080>
- 后端 Python API: <http://localhost:8000>

## 项目结构

```
three_end_aiHr/
├── frontend/                 # Vue 3 前端项目
│   ├── src/
│   │   ├── api/            # API 接口
│   │   ├── components/     # 公共组件
│   │   ├── views/          # 页面视图
│   │   ├── stores/         # 状态管理
│   │   └── router/         # 路由配置
│   └── package.json
│
├── backend-java/            # Spring Boot 后端
│   └── src/main/java/com/dfl/aihrsystem/
│       ├── controller/      # 控制器
│       ├── service/        # 业务逻辑
│       ├── mapper/         # 数据访问
│       ├── entity/         # 实体类
│       └── config/         # 配置类
│
└── backend-python/          # FastAPI AI 服务
    └── ai_interviewer/
        ├── agents/         # AI Agent
        ├── controllers/    # 控制器
        ├── services/      # 服务层
        └── schemas/       # 数据模型
```

## 配置说明

### 后端 Java

配置文件位于 `backend-java/src/main/resources/application.yml`

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ai_hr_system
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

### 后端 Python

配置文件通过环境变量或 `.env` 文件配置：

```env
OPENAI_API_KEY=your_api_key
REDIS_URL=redis://localhost:6379
QDRANT_HOST=localhost
QDRANT_PORT=6333
```

### 前端

开发环境配置位于 `frontend/.env.development`

```
VITE_API_BASE_URL=http://localhost:8080
```

<br />

## 许可证

MIT License
