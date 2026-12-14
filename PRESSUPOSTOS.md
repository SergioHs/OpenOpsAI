# OpenOps AI - Pressupostos Docker ✅

## Status: 6/6 Pressupostos Implementados

Implementação completa da infraestrutura Docker para OpenOps AI com suporte a desenvolvimento, teste e produção.

---

## 📦 O que foi criado

### 1. **Dockerfile (Multi-stage Build)**
Arquivo: `Dockerfile`

✅ Java 21 com eclipse-temurin  
✅ Maven build otimizado  
✅ JRE mínima para runtime  
✅ Health checks  
✅ Graceful shutdown  
✅ Non-root user  
✅ G1GC para containers  

```dockerfile
# Multi-stage: builder + runtime
FROM maven:3.9-eclipse-temurin-21 AS builder
FROM eclipse-temurin:21-jre-alpine
```

### 2. **docker-compose.yml (Stack Integrado)**
Arquivo: `docker-compose.yml`

✅ 4 services: backend, postgres, redis, pgadmin  
✅ Networks isoladas  
✅ Volumes persistentes  
✅ 3 Profiles: dev, test, prod  
✅ Health checks  
✅ Environment variables  

```yaml
services:
  postgres    # PostgreSQL 15 + pgvector
  redis       # Redis cache
  pgadmin     # DB management UI
  backend     # Spring Boot app
```

### 3. **PostgreSQL 15 com pgvector**
Arquivo: `docker/postgres/init.sql`

✅ pgvector extension  
✅ uuid-ossp extension  
✅ Schema openops  
✅ Permissões configuradas  

```sql
CREATE EXTENSION vector;
CREATE SCHEMA openops;
```

### 4. **Flyway Migrations**
Arquivo: `src/main/resources/db/migration/V1.0__initial_schema.sql`

✅ 5 Tabelas criadas:
  - audit_log
  - document
  - document_embedding
  - execution
  - execution_step

✅ Índices de busca  
✅ Índices vetoriais (IVFFlat)  
✅ Constraints e relationships  

### 5. **Entidades JPA (4 Entities + 4 Repositories)**

**Entidades:**
- `AuditLog.java` - Logging de operações
- `Document.java` - Armazenamento de documentos
- `Execution.java` - Tracking de execuções
- `ExecutionStep.java` - Steps de execução

**Repositórios:**
- `AuditLogRepository.java`
- `DocumentRepository.java` (com busca por keyword e embedding)
- `ExecutionRepository.java`
- `ExecutionStepRepository.java`

✅ UUIDs  
✅ Timestamps automáticos  
✅ Suporte a JSONB  
✅ Métodos de busca customizados  

### 6. **Spring Actuator & Métricas**

✅ Dependências Maven:
  - spring-boot-starter-actuator
  - micrometer-registry-prometheus

✅ Endpoints:
  - `/actuator/health` - Health status
  - `/actuator/metrics` - Métricas JVM/HTTP
  - `/actuator/prometheus` - Formato Prometheus

✅ Configuration:
  - Database health checks
  - Show details: always
  - Logging estruturado

---

## 🚀 Quick Start

### 1. Verificar Docker
```bash
docker --version
docker-compose --version
```

### 2. Configurar Ambiente
```bash
cp .env.example .env
# Editar .env e adicionar GEMINI_API_KEY
```

### 3. Start Stack
```bash
docker-compose up -d
docker-compose ps
```

### 4. Verificar Saúde
```bash
# Backend
curl http://localhost:8080/actuator/health

# PostgreSQL
docker-compose exec postgres pg_isready -U openops_user

# Redis
docker-compose exec redis redis-cli ping
```

---

## 📊 Arquitetura

```
┌──────────────────────────────────────────┐
│          Docker Compose Stack            │
├──────────────────────────────────────────┤
│                                          │
│  ┌────────────────────────────────────┐  │
│  │  Backend (Spring Boot)             │  │
│  │  :8080 - /actuator/health          │  │
│  │  :8080 - /actuator/metrics         │  │
│  └────────────────────────────────────┘  │
│          ↓                 ↓              │
│  ┌────────────┐    ┌────────────────┐    │
│  │PostgreSQL  │    │Redis           │    │
│  │15 pgvector │    │Cache           │    │
│  │:5432       │    │:6379           │    │
│  └────────────┘    └────────────────┘    │
│          ↓                                │
│  ┌────────────────────────────────────┐  │
│  │  pgAdmin (dev profile only)        │  │
│  │  :5050 - Database Management       │  │
│  └────────────────────────────────────┘  │
│                                          │
└──────────────────────────────────────────┘
     Network: openops-network (bridge)
```

---

## 📁 Estrutura de Arquivos

```
spring-ai-demo/
├── Dockerfile                    # Multi-stage build
├── docker-compose.yml            # Stack completo
├── .dockerignore                 # Docker build filters
├── .env.example                  # Template env
├── docker-setup.sh               # Setup script (Linux/Mac)
├── docker-setup.bat              # Setup script (Windows)
│
├── docker/
│   └── postgres/
│       └── init.sql              # PostgreSQL init script
│
├── src/main/java/.../
│   ├── entity/                   # 4 JPA Entities
│   │   ├── AuditLog.java
│   │   ├── Document.java
│   │   ├── Execution.java
│   │   └── ExecutionStep.java
│   │
│   └── repository/               # 4 JPA Repositories
│       ├── AuditLogRepository.java
│       ├── DocumentRepository.java
│       ├── ExecutionRepository.java
│       └── ExecutionStepRepository.java
│
├── src/main/resources/
│   ├── application.properties    # App config (atualizado)
│   └── db/migration/
│       └── V1.0__initial_schema.sql  # Flyway migration
│
├── pom.xml                       # Maven (atualizado)
├── DOCKER_SETUP.md               # Setup guide
├── PRESSUPOSTOS_DOCKER.md        # Implementation checklist
└── README.md                     # (atualizar com Docker info)
```

---

## ✅ Verificação Final

### Build Docker
```bash
cd spring-ai-demo
docker build -t openops-ai:latest .

# Output esperado: Successfully tagged openops-ai:latest
```

### Docker Compose Status
```bash
docker-compose up -d
docker-compose ps

# Output esperado: 4 services "healthy"
```

### Database Access
```bash
docker-compose exec postgres psql -U openops_user -d openops_db
# \dt openops.*
# SELECT COUNT(*) FROM openops.document;
```

### Application Endpoints
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
```

---

## 🔧 Configuração por Ambiente

### Development (padrão)
```bash
docker-compose up -d
```
- Backend com volumes hot-reload
- pgAdmin incluído (port 5050)
- Logging verboso
- Redis e PostgreSQL persistidos

### Production
```bash
docker-compose --profile prod up -d
```
- Slim images
- Sem pgAdmin
- Healthchecks estritos
- Secrets via Docker secrets

### Testing
```bash
docker-compose --profile test up -d
```
- Testcontainers configurado
- PostgreSQL efêmero
- Snapshots de testes

---

## 📝 Logs e Debugging

```bash
# Backend logs
docker-compose logs -f backend

# PostgreSQL logs
docker-compose logs -f postgres

# Redis logs
docker-compose logs -f redis

# All logs
docker-compose logs -f

# Last 50 lines
docker-compose logs --tail 50
```

---

## 🛑 Cleanup

```bash
# Stop containers
docker-compose down

# Stop + remove volumes
docker-compose down -v

# Stop + remove volumes + images
docker-compose down -v --rmi all

# System cleanup
docker system prune -a
```

---

## 📊 Próximos Passos

Pressupostos Docker completados! Próximo:

### Aula 1: MCP & RAG (11 tarefas)
- [ ] aula1-mcp-teoria
- [ ] aula1-mcp-config
- [ ] aula1-mcp-github
- [ ] aula1-mcp-git
- [ ] aula1-mcp-filesystem
- [ ] aula1-rag-teoria
- [ ] aula1-rag-gemini-config
- [ ] aula1-rag-entidade-documento
- [ ] aula1-rag-busca-simples
- [ ] aula1-frontend-basico

---

## 📚 Referências

- Dockerfile: https://docs.docker.com/engine/reference/builder/
- Docker Compose: https://docs.docker.com/compose/
- PostgreSQL pgvector: https://github.com/pgvector/pgvector
- Flyway: https://flywaydb.org/
- Spring Boot Docker: https://spring.io/guides/gs/spring-boot-docker/

---

**Status**: ✅ Ready for Aula 1

Pressupostos Docker estão 100% funcionais e prontos para o desenvolvimento de MCP & RAG.
