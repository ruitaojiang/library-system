#!/usr/bin/env bash
# ============================================================
#  图书管理系统 一键启动脚本（Linux / macOS）
#  用法：./run.sh              启动命令行界面
#        ./run.sh web          启动 Web 界面（http://localhost:8080）
#        ./run.sh web --port 9000
#  依赖：仅需 JDK 17 或更高版本
# ============================================================
set -e
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "[错误] 未找到 javac，请先安装 JDK 17+ 并配置 PATH。"
    exit 1
fi

mkdir -p out
echo "[1/2] 正在编译源码..."
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
rm -f sources.txt

echo "[2/2] 正在启动程序..."
echo ""
exec java -Dfile.encoding=UTF-8 -cp out com.library.Main "$@"
