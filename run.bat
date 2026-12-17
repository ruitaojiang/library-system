@echo off
rem ============================================================
rem  图书管理系统 一键启动脚本（Windows）
rem  用法：run.bat              启动命令行界面
rem        run.bat web          启动 Web 界面（http://localhost:8080）
rem        run.bat web 9000     指定端口
rem  依赖：仅需 JDK 17 或更高版本（javac 在 PATH 中即可）
rem ============================================================
chcp 65001 >nul
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo [错误] 未找到 javac，请先安装 JDK 17+ 并配置 PATH。
    pause
    exit /b 1
)

if not exist out mkdir out
echo [1/2] 正在编译源码...
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
    del sources.txt >nul 2>nul
    echo [错误] 编译失败，请检查上面的错误信息。
    pause
    exit /b 1
)
del sources.txt >nul 2>nul

echo [2/2] 正在启动程序...
echo.
java -Dfile.encoding=UTF-8 -cp out com.library.Main %*

endlocal
