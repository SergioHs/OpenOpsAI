# OpenOps AI - Setup & Run

## ⚡ Quick Start (2 minutos)

### 1. Configure o Ambiente

```bash
cp .env.example .env
# Edite .env e adicione sua OPENAI_API_KEY
```

### 2. Inicie a Infraestrutura

```bash
# Windows
./docker-setup.bat

```

Vai subir:
- **PostgreSQL** (porta 5432)
- **Redis** (porta 6379)
- **pgAdmin** (http://localhost:5050)

### 3. Inicie o Backend (em outro terminal)

```bash
mvn clean spring-boot:run
```

Backend fica em: **http://localhost:8080**

### 4. Teste

```bash
# Frontend
http://localhost:8080/demo.html

# API
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"repository info"}'
```

---

## 📋 Requisitos

- **Java 21** (mandatório)
- Maven 3.8+
- Docker & Docker Compose
- OPENAI_API_KEY (obtenha em [OpenAI Platform](https://platform.openai.com/api-keys))

---

## 🗂️ Estrutura do Projeto

```
src/main/java/spring/ai/example/spring_ai_demo/
├── config/           # RestTemplate, CORS
├── controller/       # ChatController (/api/chat)
├── service/          # OpenAI, Tools
├── dto/              # DTOs (ChatRequest, ChatResponse, ToolCall)
└── SpringAiDemoApplication.java

src/main/resources/
├── application.properties       # Config (porta, modelos, chaves)
├── db/migration/               # Flyway migrations
└── templates/                  # HTML frontend

docker/
├── postgres/init.sql          # Init DB script
└── Dockerfile                 # Multi-stage build

docker-compose.yml            # PostgreSQL + Redis + pgAdmin
```

---

## 🛠️ Commands Úteis

### Verificar Status

```bash
# Docker
docker-compose ps

# Health check
curl http://localhost:8080/actuator/health

# Database
docker-compose exec postgres pg_isready -U openops_user

# Redis
docker-compose exec redis redis-cli ping
```

### Logs

```bash
# Backend
mvn clean spring-boot:run  # Logs no console

# Docker
docker-compose logs -f postgres
docker-compose logs -f redis
```

### Parar Tudo

```bash
# Para containers
docker-compose down

# Para o backend (Ctrl+C no terminal onde está rodando)
```

---

## 🔧 Configuração

**Arquivo:** `src/main/resources/application.properties`

```properties
spring.application.name=openops-ai
openai.model=gpt-4o-mini                    # Mudar modelo aqui
openai.api.key=${OPENAI_API_KEY}            # Via ENV ou .env
server.port=8080
spring.web.cors.allowed-origins=*

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/openops_db
spring.datasource.username=openops_user
spring.datasource.password=openops_password
spring.jpa.hibernate.ddl-auto=validate

# Redis
spring.redis.host=localhost
spring.redis.port=6379
```

---

## 📡 API Endpoints

### Chat com Tool Calling

**POST** `/api/chat`

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Show repository info and git commits"
  }'
```

**Response:**
```json
{
  "response": "Based on the repository and git information...",
  "toolsExecuted": 2,
  "tools": [
    {
      "name": "repository_info",
      "input": "spring-ai-demo",
      "output": "Repository details...",
      "executionTime": 1,
      "timestamp": "2026-12-14T19:42:00Z"
    }
  ]
}
```

### Health Check

**GET** `/actuator/health`

```bash
curl http://localhost:8080/actuator/health
```

### Métricas

**GET** `/actuator/metrics`

```bash
curl http://localhost:8080/actuator/metrics
```

---

## 🎯 Tools Disponíveis

| Tool | Keywords | Descrição |
|------|----------|-----------|
| `repository_info` | repositório, repository | Info do repo |
| `git_command` | git, commit | Comandos Git |
| `filesystem_read` | arquivo, file | Ler arquivos |
| `code_search` | código, search, buscar | Buscar código |
| `dependency_analyzer` | dependência, dependency | Análise dependências |

**Exemplo:** "Show repository info and check git commits" → ambos os tools executam automaticamente.

---

## 🐛 Troubleshooting

### Porta 8080 em uso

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
docker-compose logs postgres
docker-compose restart postgres
```

### OPENAI_API_KEY inválida

1. Obtenha chave em: https://platform.openai.com/api-keys
2. Edite `.env` com a chave correta
3. Reinicie backend: `Ctrl+C` e `mvn clean spring-boot:run`

### Maven cache corrompido

```bash
# Windows
rmdir /s %USERPROFILE%\.m2\repository
mvn clean package -DskipTests

# Linux/Mac
rm -r ~/.m2/repository
mvn clean package -DskipTests
```

---

## 📂 Estrutura do Docker

### Services

| Serviço | Porta | Descrição |
|---------|-------|-----------|
| PostgreSQL | 5432 | Database (pgvector) |
| Redis | 6379 | Cache (opcional) |
| pgAdmin | 5050 | DB Management UI |

### Volumes

- `pgdata` - Dados PostgreSQL
- `redis-data` - Dados Redis

### Networks

- `openops-network` - Bridge network

---

## 🚀 Database Management

### Acessar PostgreSQL

```bash
docker-compose exec postgres psql -U openops_user -d openops_db

-- Inside psql:
\dt openops.*           # List tables
\d openops.document     # Describe table
SELECT * FROM openops.document;
```

### Flyway Migrations

Migrations automáticas em startup.

**Localização:** `src/main/resources/db/migration/`

**Padrão:** `V<version>__<description>.sql`

---

## 🌐 Frontend

Acesse: **http://localhost:8080/demo.html**

Exemplo de interação:
1. Digite: "repository info"
2. Clique "Send"
3. Frontend chama `/api/chat`
4. Backend executa tools automaticamente
5. Response mostra ferramentas usadas

---

## ✅ Checklist

- [ ] Java 21 instalado
- [ ] Docker & Docker Compose rodando
- [ ] `.env` configurado com OPENAI_API_KEY
- [ ] `docker-setup.bat` ou `docker-setup.sh` executado
- [ ] Containers PostgreSQL, Redis, pgAdmin rodando
- [ ] Backend iniciado com `mvn clean spring-boot:run`
- [ ] Frontend acessível em http://localhost:8080/demo.html
- [ ] API respondendo em http://localhost:8080/api/chat

---

## 📚 Próximos Passos

- [ ] Implementar MCPs reais (GitHub, Git, Filesystem)
- [ ] Adicionar RAG com embeddings
- [ ] Integrar pgvector para busca semântica
- [ ] Observability (Prometheus, Jaeger)
- [ ] Frontend React completo
- [ ] Streaming de respostas

---

**Pronto! 🎉** Projeto em pé com tool calling funcional. Qualquer dúvida, consulte os logs ou GitHub issues.
