@echo off
REM Script para rodar o projeto OpenOps AI - Tool Calling Demo

setlocal enabledelayedexpansion

echo.
echo 🚀 OpenOps AI - Tool Calling Demo
echo ==================================
echo.

REM Set Java Home
set JAVA_HOME=C:\Program Files\Java\jdk-21.0.10+7
set PATH=%JAVA_HOME%\bin;%PATH%

REM Verificar Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ Java 21 not found!
    echo    Set: JAVA_HOME=C:\Program Files\Java\jdk-21.0.10+7
    pause
    exit /b 1
)

echo ✓ Java 21 detected

echo.
echo Building project...
call mvn clean package -DskipTests -q
if errorlevel 1 (
    echo ❌ Build failed
    pause
    exit /b 1
)
echo ✓ Build complete

echo.
echo Starting server...

REM Set API Key if not already set
if not defined GEMINI_API_KEY (
    set GEMINI_API_KEY=test-key
)

echo   API Key: %GEMINI_API_KEY:~0,10%...
echo.
echo 📡 Server will start on http://localhost:8080
echo 🌐 Open: http://localhost:8080/demo.html
echo.

java -jar target\spring-ai-demo-0.0.1-SNAPSHOT.jar

endlocal
pause
