#!/usr/bin/env bash
# ============================================================
#  图书管理系统 一键启动脚本（Linux / macOS）
#  用法：./run.sh              启动命令行界面
#        ./run.sh web          启动 Web 界面（http://localhost:8080）
#        ./run.sh web --port 9000
#  依赖：仅需 JDK 17 或更高版本（优先 JAVA_HOME，其次 PATH 中的 javac）
# ============================================================
set -e
cd "$(dirname "$0")"

# 多版本 JDK 共存时优先用 JAVA_HOME，否则用 PATH
if [ -n "${JAVA_HOME}" ] && [ -x "${JAVA_HOME}/bin/javac" ]; then
    JAVAC="${JAVA_HOME}/bin/javac"
    JAVA="${JAVA_HOME}/bin/java"
else
    JAVAC="javac"
    JAVA="java"
fi

if ! command -v "${JAVAC}" >/dev/null 2>&1; then
    echo "[错误] 未找到 javac。请安装 JDK 17+，并把 bin 目录加入 PATH 或设置 JAVA_HOME。"
    exit 1
fi

mkdir -p out
echo "[1/2] 正在编译源码..."
# 源码路径逐个加引号，兼容含空格或中文的项目目录
find src -name "*.java" -print0 | while IFS= read -r -d '' f; do printf '"%s"\n' "$f"; done > sources.txt
"${JAVAC}" -encoding UTF-8 -d out @sources.txt
rm -f sources.txt

echo "[2/2] 正在启动程序..."
echo ""
exec "${JAVA}" -cp out com.library.Main "$@"
