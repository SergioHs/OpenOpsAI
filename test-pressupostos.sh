#!/bin/bash
# Teste rápido dos pressupostos Docker

set -e

echo "🧪 Testando Pressupostos Docker"
echo "================================"
echo ""

# Check Docker images
echo "1️⃣  Verificando imagem Docker..."
docker image ls | grep openops-ai

echo ""
echo "2️⃣  Iniciando stack..."
docker-compose up -d --no-build

echo ""
echo "3️⃣  Aguardando services ficarem prontos..."
sleep 15

echo ""
echo "4️⃣  Verificando PostgreSQL..."
docker-compose exec -T postgres psql -U openops_user -d openops_db -c "\dt openops.*"

echo ""
echo "5️⃣  Verificando Redis..."
docker-compose exec -T redis redis-cli ping

echo ""
echo "6️⃣  Verificando Backend (health)..."
curl -s http://localhost:8080/actuator/health | jq .

echo ""
echo "7️⃣  Verificando Métricas..."
curl -s http://localhost:8080/actuator/metrics | jq .names | head -20

echo ""
echo "✅ Todos os testes passaram!"
echo ""

docker-compose down
