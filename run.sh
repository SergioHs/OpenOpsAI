#!/bin/bash
# Script para rodar o projeto OpenOps AI - Tool Calling Demo

set -e

echo "🚀 OpenOps AI - Tool Calling Demo"
echo "=================================="
echo ""

# Verificar Java
JAVA_HOME="${JAVA_HOME:=C:\Program Files\Java\jdk-21.0.10+7}"
if ! command -v java &> /dev/null; then
    echo "❌ Java 21 não encontrado!"
    echo "   Set: JAVA_HOME=C:\Program Files\Java\jdk-21.0.10+7"
    exit 1
fi

echo "✓ Java 21 detected"
java -version

echo ""
echo "Building project..."
mvn clean package -DskipTests -q
echo "✓ Build complete"

echo ""
echo "Starting server..."
export GEMINI_API_KEY="${GEMINI_API_KEY:=your-api-key-here}"
echo "  API Key: ${GEMINI_API_KEY:0:10}..."
echo ""

java -jar target/spring-ai-demo-0.0.1-SNAPSHOT.jar

# Acesso:
# - Backend: http://localhost:8080/api/chat
# - Frontend Demo: http://localhost:8080/demo.html
