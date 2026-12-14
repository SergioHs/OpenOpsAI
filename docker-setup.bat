@echo off
REM OpenOps AI - Docker Setup Script (Windows)

echo.
echo 🐳 OpenOps AI - Docker Setup
echo ================================
echo.

REM Check Docker
docker --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Docker não está instalado. Instale em https://www.docker.com
    pause
    exit /b 1
)

docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo ❌ Docker Compose não está instalado.
    pause
    exit /b 1
)

echo ✅ Docker e Docker Compose encontrados
docker --version
docker-compose --version
echo.

REM Check .env
if not exist .env (
    echo ⚠️  Arquivo .env não encontrado. Criando a partir de .env.example...
    copy .env.example .env
    echo 📝 Edite .env e adicione sua GEMINI_API_KEY
    echo.
    pause
    exit /b 1
)

REM Build images
echo.
echo 🔨 Building Docker images...
docker-compose build

REM Start containers
echo.
echo 🚀 Starting containers (dev profile)...
docker-compose up -d

REM Wait for health checks
echo.
echo ⏳ Aguardando services ficarem saudáveis...
timeout /t 10 /nobreak

REM Display status
echo.
echo 📊 Status dos services:
docker-compose ps

REM Display info
echo.
echo ✅ Setup Completo!
echo.
echo 📍 Services disponíveis:
echo   Backend:  http://localhost:8080
echo   Metrics:  http://localhost:8080/actuator/metrics
echo   Health:   http://localhost:8080/actuator/health
echo   pgAdmin:  http://localhost:5050 (admin@openops.local / admin123)
echo.
echo 📊 Database:
echo   Host: localhost
echo   Port: 5432
echo   User: openops_user
echo   Pass: openops_password
echo   DB:   openops_db
echo.
echo 📝 Logs:
echo   docker-compose logs -f backend
echo   docker-compose logs -f postgres
echo.
echo 🛑 Stop:
echo   docker-compose down
echo.
pause
