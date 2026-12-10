# OpenOps AI - Tool Calling Demo

Agentic Operations Assistant com **Tool Calling** implementado em Spring Boot 3.3.0 + Java 21.

## 🚀 Funcionalidades Implementadas

- ✅ **API REST** para chat com Gemini 
- ✅ **Tool Calling Simulation** com 5 exemplos de tools
- ✅ **CORS habilitado** para frontend
- ✅ **Detecção automática** de keywords para disparar tools
- ✅ **Execução de tools** e retorno de resultados para Gemini
- ✅ **Build com Maven** e JAR executável

## 📋 Tools Disponíveis

| Tool | Keyword | Descrição |
|------|---------|-----------|
| `repository_info` | repositório, repository | Info sobre repositórios |
| `git_command` | git, commit | Comandos Git (log, status, etc) |
| `filesystem_read` | arquivo, file | Leitura de arquivos |
| `code_search` | código, search, buscar | Busca em código |
| `dependency_analyzer` | dependência, dependency | Análise de dependências |

## 🛠️ Setup

### Requisitos
- **Java 21** (C:\Program Files\Java\jdk-21.0.10+7)
- Maven 3.8+

### Instalação

```bash
cd C:\www\spring-ai-demo

# Build
mvn clean package -DskipTests

# Run com API key (obtenha em https://aistudio.google.com)
set GEMINI_API_KEY=your-actual-api-key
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
  "tool_calls": [
    {
      "tool_name": "repository_info",
      "tool_input": "spring-ai-demo",
      "tool_output": "Repository: spring-ai-demo\nStatus: Active\n...",
      "execution_time_ms": 1,
      "timestamp": "2026-12-10T19:29:25.493Z"
    },
    {
      "tool_name": "git_command",
      "tool_input": "log",
      "tool_output": "commit a1b2c3d4...",
      "execution_time_ms": 0,
      "timestamp": "2026-12-10T19:29:25.510Z"
    }
  ]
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
5. GeminiService.chat(contexto) → Gemini API
       ↓
6. Response + tool_calls retornam ao cliente
```

## 📂 Estrutura do Projeto

```
src/main/java/spring/ai/example/spring_ai_demo/
├── config/
│   ├── RestClientConfig.java      # RestTemplate bean
│   └── WebConfig.java              # CORS config
├── controller/
│   └── ChatController.java         # API endpoints
├── service/
│   ├── GeminiService.java         # Chamadas à API Gemini
│   └── ToolService.java           # Tool execution
├── dto/
│   └── ToolCall.java              # Tool call record
└── SpringAiDemoApplication.java   # Main
```

## 🧪 Teste com PowerShell

```powershell
# Setup
$env:GEMINI_API_KEY = "your-api-key"
$json = @{"message"="Show repository info"} | ConvertTo-Json

# Test
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/chat" `
  -Method POST -ContentType "application/json" -Body $json
  
$response.Content | ConvertFrom-Json | ConvertTo-Json
```

## 🔮 Próximos Passos

- Integrar com MCPs reais (GitHub, Git, Filesystem)
- Adicionar persistência com PostgreSQL
- Implementar Redis para caching
- Adicionar observability (metrics, traces)
- Criar frontend React completo
- Suportar streaming de respostas

## 📝 Notas

- Atualmente usa **simulação de tools** para demonstração do conceito
- API key do Gemini é obrigatória para respostas reais
- Tool calling é detectado por keywords simples - pode ser expandido
- Sem Spring AI BOM/starter - usando RestTemplate direto com Gemini API
- **Java 21** é mandatório

