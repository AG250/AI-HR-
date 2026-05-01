@echo off
chcp 65001 >nul
title AI 面试系统 - 一键启动脚本

echo ========================================
echo   AI 面试系统 - 一键启动脚本
echo ========================================
echo.
echo 启动顺序:
echo 1. 检查环境依赖
echo 2. 启动 Python 后端 (端口 8000)
echo 3. 启动 Java 后端 (端口 8080)
echo 4. 启动前端 (端口 5173)
echo.
echo 请按 Ctrl+C 停止所有服务
echo ========================================
echo.

REM ==================== 检查环境 ====================
echo [1/6] 检查环境依赖...
echo.

REM 检查 Python
python --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误：未检测到 Python，请先安装 Python 3.12
    pause
    exit /b 1
)
echo ✓ Python 已安装

REM 检查 Java
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误：未检测到 Java，请先安装 JDK 21
    pause
    exit /b 1
)
echo ✓ Java 已安装

REM 检查 Node.js
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 错误：未检测到 Node.js，请先安装 Node.js
    pause
    exit /b 1
)
echo ✓ Node.js 已安装

REM 检查 MySQL
echo.
echo [2/6] 检查 MySQL 服务状态...
sc query MySQL80 >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠ 警告：未检测到 MySQL80 服务，请确保 MySQL 已启动
    echo   如果 MySQL 服务名不同，请手动修改此脚本
) else (
    echo ✓ MySQL 服务已安装
)

REM 检查 Redis
echo.
echo [3/6] 检查 Redis 服务状态...
sc query Redis >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠ 警告：未检测到 Redis 服务，请确保 Redis 已启动
) else (
    echo ✓ Redis 服务已安装
)

echo.
echo [4/6] 检查 Python 后端配置...
if not exist "backend-python\.env" (
    echo ⚠ 警告：backend-python\.env 文件不存在
    echo   将创建示例 .env 文件，请填入你的 API Key
    echo.
    echo DEEPSEEK_API_KEY=YOUR_API_KEY_HERE > backend-python\.env
    echo DEEPSEEK_API_BASE=https://api.deepseek.com/v1 >> backend-python\.env
    echo ✓ 已创建示例 .env 文件，请修改为正确的 API Key
) else (
    echo ✓ .env 文件已存在
)

echo.
echo [5/6] 安装 Python 依赖...
cd /d "%~dp0backend-python"
if exist "requirements.txt" (
    echo 正在安装 Python 依赖...
    pip install -r requirements.txt -q
    if %errorlevel% neq 0 (
        echo ⚠ 警告：Python 依赖安装可能失败，请手动运行：pip install -r requirements.txt
    ) else (
        echo ✓ Python 依赖安装完成
    )
)

echo.
echo [6/6] 安装前端依赖...
cd /d "%~dp0frontend"
if exist "package.json" (
    if not exist "node_modules" (
        echo 正在安装前端依赖...
        call npm install
        if %errorlevel% neq 0 (
            echo ⚠ 警告：前端依赖安装可能失败，请手动运行：npm install
        ) else (
            echo ✓ 前端依赖安装完成
        )
    ) else (
        echo ✓ node_modules 已存在，跳过安装
    )
)

cd /d "%~dp0"

echo.
echo ========================================
echo   环境检查完成，开始启动服务...
echo ========================================
echo.

REM ==================== 启动服务 ====================

REM 启动 Python 后端
echo [1/3] 启动 Python 后端...
echo 日志文件：backend-python\python_server.log
echo.
start "AI 面试系统 - Python 后端" cmd /k "cd /d backend-python && python main.py > python_server.log 2>&1"
timeout /t 5 /nobreak >nul
echo ✓ Python 后端已启动 (端口 8000)
echo.

REM 启动 Java 后端
echo [2/3] 启动 Java 后端...
echo 日志文件：backend-java\java_server.log
echo.
start "AI 面试系统 - Java 后端" cmd /k "cd /d backend-java && mvn spring-boot:run > java_server.log 2>&1"
timeout /t 10 /nobreak >nul
echo ✓ Java 后端已启动 (端口 8080)
echo.

REM 启动前端
echo [3/3] 启动前端...
echo 日志文件：frontend\frontend_server.log
echo.
start "AI 面试系统 - 前端" cmd /k "cd /d frontend && npm run dev > frontend_server.log 2>&1"
timeout /t 5 /nobreak >nul
echo ✓ 前端已启动 (端口 5173)
echo.

echo ========================================
echo   所有服务已启动！
echo ========================================
echo.
echo 访问地址:
echo   前端：http://localhost:5173
echo   Java 后端 API: http://localhost:8080
echo   Python API 文档：http://localhost:8000/docs
echo.
echo 日志文件位置:
echo   Python: backend-python\python_server.log
echo   Java: backend-java\java_server.log
echo   前端：frontend\frontend_server.log
echo.
echo 停止服务:
echo   关闭对应的命令行窗口即可
echo.
echo 按任意键查看服务状态...
pause >nul

REM 检查服务状态
echo.
echo ========================================
echo   服务状态检查
echo ========================================
echo.

REM 检查 Python 端口 8000
netstat -ano | findstr ":8000" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Python 后端 (端口 8000) - 运行中
) else (
    echo ❌ Python 后端 (端口 8000) - 未启动
)

REM 检查 Java 端口 8080
netstat -ano | findstr ":8080" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Java 后端 (端口 8080) - 运行中
) else (
    echo ❌ Java 后端 (端口 8080) - 未启动
)

REM 检查前端端口 5173
netstat -ano | findstr ":5173" >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ 前端 (端口 5173) - 运行中
) else (
    echo ❌ 前端 (端口 5173) - 未启动
)

echo.
echo ========================================
echo 启动完成！请在浏览器访问：http://localhost:5173
echo ========================================
echo.
pause
