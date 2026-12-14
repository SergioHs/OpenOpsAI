# OpenOps AI - Docker Setup Guide

## Quick Start

### 1. Prerequisites
- Docker Desktop (Windows/Mac) ou Docker + Docker Compose (Linux)
- 4GB RAM disponível para containers
- Git instalado

### 2. Clone & Configure

```bash
git clone https://github.com/SergioHs/OpenOpsAI.git
cd spring-ai-demo

# Copiar arquivo de ambiente
cp .env.example .env

# Editar .env e adicionar sua Gemini API key
# GEMINI_API_KEY=sk-your-key-here
```

### 3. Start Containers

```bash
# Build e start todos os containers (dev profile)
docker-compose up -d

# Verificar status
docker-compose ps

# Ver logs
docker-compose logs -f backend
```

### 4. Verificar Saúde

```bash
# Health check do backend
curl http://localhost:8080/actuator/health

# Métricas Prometheus
curl http://localhost:8080/actuator/metrics

# pgAdmin (ferramentas DB)
# Abra: http://localhost:5050
# Email: admin@openops.local
# Senha: admin123
```

## Estrutura Docker

### Services

**backend** - Spring Boot application
- Porta: 8080
- Dependências: PostgreSQL, Redis
- Health check: `/actuator/health`

**postgres** - PostgreSQL 15 com pgvector
- Porta: 5432
- Database: openops_db
- User: openops_user
- Password: openops_password
- Persistence: Volume `pgdata`

**redis** - Redis cache (opcional)
- Porta: 6379
- Persistence: Volume `redis-data`

**pgadmin** - Database management UI (dev only)
- Porta: 5050
- Email: admin@openops.local
- Senha: admin123

## Profiles

### Development (default)
```bash
docker-compose up -d
```
Inclui: backend, postgres, redis, pgadmin
Hot-reload volumes configurados

### Production
```bash
docker-compose --profile prod up -d
```
Slim images, sem pgadmin

### Testing
```bash
docker-compose --profile test up -d
```
Testcontainers configurado

## Commands

### Start
```bash
docker-compose up -d              # Background
docker-compose up                 # Foreground
docker-compose up --build         # Rebuild images
```

### View Logs
```bash
docker-compose logs -f backend    # Follow backend logs
docker-compose logs postgres      # PostgreSQL logs
docker-compose logs --tail 50     # Last 50 lines all services
```

### Stop & Cleanup
```bash
docker-compose down               # Stop containers
docker-compose down -v            # Stop + remove volumes
docker-compose down --rmi all     # Stop + remove images
```

### Database Management

#### Access PostgreSQL
```bash
docker exec -it openops-postgres psql -U openops_user -d openops_db

-- Inside psql:
\dt openops.*           # List tables
\d openops.document     # Describe table
SELECT * FROM openops.document;
```

#### Flyway Migrations
```bash
# Ver status de migrations
docker-compose logs backend | grep Flyway

# Migrations automáticas em startup
# Localização: src/main/resources/db/migration/
```

#### Redis CLI
```bash
docker exec -it openops-redis redis-cli
> KEYS *
> FLUSHDB
```

## Environment Variables

Ver `.env` - Configure aqui:
- `GEMINI_API_KEY` - Google Gemini API key (obrigatório para Aula 1+)
- `POSTGRES_PASSWORD` - Database password
- `SPRING_PROFILES_ACTIVE` - dev/prod
- `LOGGING_LEVEL_*` - Log levels

## Troubleshooting

### Ports em uso
```powershell
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### PostgreSQL não conecta
```bash
# Verificar container está rodando
docker-compose ps

# Ver logs PostgreSQL
docker-compose logs postgres

# Health check
docker-compose exec postgres pg_isready -U openops_user
```

### Redis não disponível
```bash
# Reiniciar Redis
docker-compose restart redis

# Testar conexão
docker-compose exec redis redis-cli ping
```

### Rebuild tudo
```bash
docker-compose down -v
docker system prune -a
docker-compose up -d --build
```

## Development Workflow

### Local Testing
1. Modify code em `src/`
2. Backend recompila automaticamente (volumes configurados)
3. Verificar logs: `docker-compose logs -f backend`

### Database Schema Changes
1. Criar nova migration: `src/main/resources/db/migration/V1.1__<description>.sql`
2. Restart backend: `docker-compose restart backend`
3. Flyway executa automaticamente

### Debug
```bash
# Conectar debugger na porta 5005
docker-compose exec backend sh
# Dentro do container:
# jps -l
# jdwp-shellifier
```

## Performance

### Reduzir uso de RAM
```bash
# Ajustar Java heap em docker-compose.yml
JAVA_OPTS: "-Xmx512m -Xms256m"
```

### Cache
```bash
docker-compose exec redis redis-cli
> DBSIZE
> FLUSHDB
```

### Logs Grandes
```bash
docker-compose logs --tail 10 backend
docker system prune  # Remove unused data
```

## Production Deployment

### Pre-deployment
```bash
# Test
docker-compose --profile test up

# Build prod images
docker-compose --profile prod build

# Scan vulnerabilities
docker scan openops-ai:latest
```

### Deploy
```bash
# Push to registry
docker tag openops-ai:latest myregistry/openops-ai:v1.0
docker push myregistry/openops-ai:v1.0

# Deploy em Kubernetes (Helm charts em development)
helm install openops-ai ./helm-charts
```

---

**Próximos Passos:**
- [ ] Aula 1: MCP & RAG
- [ ] Aula 2: Embeddings & Semantic Search
- [ ] Aula 3: Observability & Deployment
