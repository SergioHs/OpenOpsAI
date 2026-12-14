# OpenOps AI - Tool Calling MVP

Assistente de Operações com **Tool Calling** implementado em Spring Boot 3.3.0 + Java 21.

## 🚀 Funcionalidades

- ✅ **API REST** para chat com OpenAI (GPT-4o-mini)
- ✅ **Tool Calling** com 5 exemplos de tools simuladas
- ✅ **CORS habilitado** para frontend
- ✅ **Detecção automática** de keywords para disparar tools
- ✅ **Execução de tools** e retorno de resultados para LLM
- ✅ **Build com Maven** e JAR executável

## 📋 Tools Disponíveis

| Tool | Keyword | Descrição |
|------|---------|-----------|
| `repository_info` | repositório, repository | Informações do repositório |
| `git_command` | git, commit | Comandos Git (log, status, etc) |
| `filesystem_read` | arquivo, file | Leitura de arquivos |
| `code_search` | código, search, buscar | Busca em código |
| `dependency_analyzer` | dependência, dependency | Análise de dependências |

## 🛠️ Setup

### Requisitos
- **Java 21** (C:\Program Files\Java\jdk-21.0.10+7)
- Maven 3.8+
- **OpenAI API Key** (obtenha em https://platform.openai.com/api-keys)

### Instalação

```bash
git clone https://github.com/SergioHs/OpenOpsAI.git
cd spring-ai-demo

# Copiar template de config
cp src/main/resources/application.properties.example src/main/resources/application.properties

# Adicionar sua chave OpenAI no arquivo application.properties
# openai.api.key=sk-proj-...
```

### Build e Execução

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/spring-ai-demo-0.0.1-SNAPSHOT.jar
```

Servidor inicia em `http://localhost:8080`

## 📡 API

### Chat com Tool Calling

**Endpoint:** `POST /api/chat`

**Request:**
```json
{
  "message": "Show me the repository info and git commits"
}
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
      "output": "Repository: spring-ai-demo...",
      "executionTime": 1,
      "timestamp": "2026-12-14T19:42:00Z"
    }
  ]
}
```

### Listar Modelos Disponíveis

**Endpoint:** `GET /api/models`

**Response:**
```json
{
  "models": ["gpt-4o", "gpt-4o-mini", "gpt-4-turbo", "gpt-4", "gpt-3.5-turbo"]
}
```

## 🔄 Fluxo de Tool Calling

```
1. User Message → ChatController
       ↓
2. ToolService.detectAndExecuteTools(message)
       ↓
3. Tools executam com base em keywords
       ↓
4. Resultados combinados em contexto
       ↓
5. OpenAIService.chat(contexto) → OpenAI API
       ↓
6. Response + tools retornam ao cliente
```

## 📂 Estrutura do Projeto

```
src/main/java/spring/ai/example/spring_ai_demo/
├── config/
│   ├── RestClientConfig.java      # RestTemplate bean
│   └── WebConfig.java              # CORS config
├── controller/
│   └── ChatController.java         # POST /api/chat, GET /api/models
├── service/
│   ├── OpenAIService.java         # Chamadas à API OpenAI
│   └── ToolService.java           # 5 tools simuladas
├── dto/
│   ├── ChatRequest.java           # Request DTO
│   ├── ChatResponse.java          # Response DTO
│   └── ToolCall.java              # Tool call record
└── SpringAiDemoApplication.java   # Main
```

## 🧪 Teste com PowerShell

```powershell
# Test
$json = @{"message"="Show repository info"} | ConvertTo-Json
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/chat" `
  -Method POST -ContentType "application/json" -Body $json
  
$response | ConvertTo-Json -Depth 10
```

## 🌐 Frontend Web

Acesse a interface interativa em: **http://localhost:8080/demo.html**

## 🔮 Próximos Passos

- Integrar com MCPs reais (GitHub, Git, Filesystem)
- Adicionar persistência com PostgreSQL
- Implementar Redis para caching
- Adicionar observability (Prometheus, Jaeger)
- Criar frontend React completo
- Suportar streaming de respostas

## ⚠️ Notas Importantes

1. **Java 21 é mandatório**
2. **Spring AI não é usado** - Usamos RestTemplate direto com OpenAI API
3. **Tools são simuladas** - Demonstram o conceito; MCPs reais virão depois
4. **API Key** - Configurada em `application.properties` (git-ignored)
5. **CORS habilitado** - Frontend pode fazer requests

## 📝 Configuração

Arquivo: `src/main/resources/application.properties`

```properties
spring.application.name=openops-ai
openai.model=gpt-4o-mini
openai.api.key=sk-proj-...
server.port=8080
```

