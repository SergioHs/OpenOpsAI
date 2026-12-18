# OpenOps AI - Simple Starter

Assistente de IA com integração OpenAI e detecção de ferramentas (Tool Calling).

## ⚡ Quick Start

### 1. Configure a chave OpenAI

```bash
cp .env.example .env
# Edite .env e adicione sua OPENAI_API_KEY
```

Obtenha a chave em: https://platform.openai.com/api-keys

### 2. Inicie a aplicação

```bash
mvn clean spring-boot:run
```

A aplicação estará em: **http://localhost:8080**

### 3. Teste a API

```bash
# Frontend
http://localhost:8080/index.html

# API
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"repository info"}'
```

## 📋 Requisitos

- Java 21+
- Maven 3.8+
- OpenAI API key

## 🗂️ Estrutura

```
src/main/java/spring/ai/example/spring_ai_demo/
├── controller/     # API endpoints
├── service/        # OpenAI & Tool services
├── dto/            # Data transfer objects
└── config/         # Configuration
```

## 🔧 Configuração

Variáveis de ambiente em `.env`:

- `OPENAI_API_KEY` - Chave da OpenAI (obrigatório)
- `SERVER_PORT` - Porta do servidor (padrão: 8080)
- `LOGGING_LEVEL_*` - Níveis de log

## 📡 Endpoints

### POST `/api/chat`

Envia mensagem e retorna resposta com tool calls executados.

**Request:**
```json
{
  "message": "diga um piada",
  "model": "gpt-4o-mini"
}
```

**Response:**
```json
{
  "response": "...",
  "tool_calls": [...]
}
```

### GET `/api/models`

Lista modelos disponíveis.

## 📚 Recursos

- OpenAI API (gpt-4o-mini)
- Tool Calling automático
- API REST simples
- Sem banco de dados
- Sem dependências externas pesadas
