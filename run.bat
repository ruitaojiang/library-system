@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"

rem ============================================================
rem  Library Management System - Windows launcher
rem
rem  Usage:
rem    run.bat                   start the command line interface
rem    run.bat web               start the web UI at http://localhost:8080
rem    run.bat web --port 9000   start the web UI on another port
rem    run.bat --empty           skip the demo data on first run
rem
rem  Requires: JDK 17 or newer. Either put javac/java on PATH,
rem            or set JAVA_HOME to the JDK home directory.
rem
rem  IMPORTANT - keep this file ASCII-only with CRLF line endings.
rem  cmd.exe parses .bat files using the current console code page:
rem  non-ASCII text (e.g. Chinese) or LF-only endings make cmd
rem  mis-parse the parenthesised blocks below, and the window closes
rem  at once with a syntax error. The .gitattributes file in this
rem  repo stores *.bat with CRLF verbatim to protect that.
rem ============================================================

rem --- pick the JDK: JAVA_HOME first, then PATH ---
set "JAVAC=javac"
set "JAVA=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAVA=%JAVA_HOME%\bin\java.exe"
)

rem --- make sure a JDK (not just a JRE) is available ---
"%JAVAC%" -version >nul 2>nul
if errorlevel 1 (
    echo.
    echo [ERROR] JDK 17 or newer was not found.
    echo         Install a JDK, then either add its bin folder to PATH,
    echo         or set JAVA_HOME to the JDK home directory.
    echo.
    pause
    exit /b 1
)

rem --- compile ---
rem The source list is kept plain ASCII on purpose. Three traps are
rem avoided at once:
rem
rem  1. Paths are relative to this folder, so the list never contains
rem     the project folder name. If that name is Chinese, cmd would
rem     write it in the console code page (e.g. GBK) while javac 18+
rem     reads @argfiles as UTF-8, and the paths would be garbled.
rem  2. Every entry is quoted, and quoted entries have their backslashes
rem     turned into forward slashes. javac's @argfile parser treats a
rem     backslash inside quotes as an escape character, so
rem     "src\com\library\Main.java" would be read as srccomlibraryMain.java
rem     and javac would report a missing file. Windows accepts forward
rem     slashes, so "src/com/library/Main.java" is both safe and valid.
rem
rem Note: delayed expansion is enabled, so a path containing "!" is not
rem supported. That is a cmd limitation, not a Java one.
set "ROOT=%CD%"
if "%ROOT:~-1%"=="\" set "ROOT=%ROOT:~0,-1%"

if not exist "out" mkdir "out"
echo [1/2] Compiling sources...
( for /r "src" %%f in (*.java) do (
    set "one=%%f"
    set "one=!one:*%ROOT%\=!"
    echo "!one:\=/!"
) ) > "sources.txt"

"%JAVAC%" -encoding UTF-8 -d "out" @"sources.txt"
if errorlevel 1 (
    del "sources.txt" >nul 2>nul
    echo.
    echo [ERROR] Compilation failed, see the messages above.
    echo         Most common causes: a JDK older than 17, or a source
    echo         file with a syntax error. Fix it and run again.
    echo.
    pause
    exit /b 1
)
del "sources.txt" >nul 2>nul

rem --- run ---
echo [2/2] Starting...
echo.
"%JAVA%" -cp "out" com.library.Main %*
set "EXITCODE=%ERRORLEVEL%"

echo.
pause
endlocal & exit /b %EXITCODE%
