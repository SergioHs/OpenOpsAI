#!/bin/bash
# OpenOps AI - Docker Setup Script (Linux/Mac)

set -e

echo "🐳 OpenOps AI - Docker Setup"
echo "================================"

# Check Docker
if ! command -v docker &> /dev/null; then
    echo "❌ Docker não está instalado. Instale em https://www.docker.com"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose não está instalado."
    exit 1
fi

echo "✅ Docker e Docker Compose encontrados"
docker --version
docker-compose --version

# Check .env
if [ ! -f .env ]; then
    echo "⚠️  Arquivo .env não encontrado. Criando a partir de .env.example..."
    cp .env.example .env
    echo "📝 Edite .env e adicione sua GEMINI_API_KEY"
    exit 1
fi

# Build images
echo ""
echo "🔨 Building Docker images..."
docker-compose build

# Start containers
echo ""
echo "🚀 Starting containers (dev profile)..."
docker-compose up -d

# Wait for health checks
echo ""
echo "⏳ Aguardando services ficarem saudáveis..."
sleep 10

# Health checks
echo ""
echo "🏥 Verificando saúde dos services..."

echo -n "PostgreSQL: "
docker-compose exec -T postgres pg_isready -U openops_user > /dev/null 2>&1 && echo "✅ OK" || echo "❌ ERRO"

echo -n "Redis: "
docker-compose exec -T redis redis-cli ping > /dev/null 2>&1 && echo "✅ OK" || echo "❌ ERRO"

echo -n "Backend: "
sleep 5
curl -s http://localhost:8080/actuator/health > /dev/null && echo "✅ OK" || echo "⏳ Iniciando..."

# Display info
echo ""
echo "✅ Setup Completo!"
echo ""
echo "📍 Services disponíveis:"
echo "  Backend:  http://localhost:8080"
echo "  Metrics:  http://localhost:8080/actuator/metrics"
echo "  Health:   http://localhost:8080/actuator/health"
echo "  pgAdmin:  http://localhost:5050 (admin@openops.local / admin123)"
echo ""
echo "📊 Database:"
echo "  Host: localhost"
echo "  Port: 5432"
echo "  User: openops_user"
echo "  Pass: openops_password"
echo "  DB:   openops_db"
echo ""
echo "📝 Logs:"
echo "  docker-compose logs -f backend"
echo "  docker-compose logs -f postgres"
echo ""
echo "🛑 Stop:"
echo "  docker-compose down"
echo ""
