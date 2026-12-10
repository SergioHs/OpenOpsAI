# OpenOps AI - Tool Calling Demo

## ✅ Projeto Implementado com Sucesso!

Este é o **MVP base** do OpenOps AI com **Tool Calling** funcional usando:
- **Spring Boot 3.3.0**
- **Java 21**
- **Gemini API**
- **Simulação de Tools** (Repository, Git, Filesystem, CodeSearch, Dependency)

## 🚀 Como Usar

### 1. Compilar

```bash
mvn clean package -DskipTests
```

JAR gerado: `target/spring-ai-demo-0.0.1-SNAPSHOT.jar`

### 2. Rodar

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY = "your-api-key"
java -jar target/spring-ai-demo-0.0.1-SNAPSHOT.jar
```

**Ou execute o script:**
```bash
.\run.bat
```

### 3. Acessar

- **Frontend Demo**: http://localhost:8080/demo.html
- **API Endpoint**: http://localhost:8080/api/chat

## 📡 Teste a API

```powershell
$json = @{"message"="Check repository and git commits"} | ConvertTo-Json
$response = Invoke-WebRequest -Uri "http://localhost:8080/api/chat" `
  -Method POST -ContentType "application/json" -Body $json
  
$response.Content | ConvertFrom-Json | ConvertTo-Json -Depth 10
```

**Resposta (exemplo):**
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
    }
  ]
}
```

## 🛠️ Arquitetura

```
Request
   ↓
ChatController.chat()
   ↓
ToolService.detectAndExecuteTools()  → Executa tools baseado em keywords
   ↓
buildContext() → Combina resultado das tools
   ↓
GeminiService.chat(contexto) → Chama Gemini API
   ↓
Response (response + tool_calls)
```

## 📂 Estrutura

```
src/main/java/spring/ai/example/spring_ai_demo/
├── config/
│   ├── RestClientConfig.java      # RestTemplate bean
│   └── WebConfig.java              # CORS config
├── controller/
│   └── ChatController.java         # POST /api/chat
├── service/
│   ├── GeminiService.java         # Chamadas à API Gemini
│   └── ToolService.java           # 5 tools simuladas
├── dto/
│   └── ToolCall.java              # Tool call record
└── SpringAiDemoApplication.java   # Main
```

## 🧪 Teste com Keywords

Mensagens que acionam tools:

| Keyword | Tool Disparado |
|---------|-----------------|
| `repositório`, `repository` | repository_info |
| `git`, `commit` | git_command |
| `arquivo`, `file` | filesystem_read |
| `código`, `search`, `buscar` | code_search |
| `dependência`, `dependency` | dependency_analyzer |

**Exemplos:**
```
"Show repository info" → repository_info
"Check git commits" → git_command
"Read pom.xml file" → filesystem_read
"Search for Chat code" → code_search
"Analyze dependencies" → dependency_analyzer
"Multiple: repo + git" → repository_info + git_command
```

## 🔮 Próximas Etapas

- [ ] Integrar com MCPs reais (GitHub, Git, Filesystem)
- [ ] Adicionar PostgreSQL + pgvector
- [ ] Implementar Redis cache
- [ ] Adicionar observability (Prometheus, Jaeger)
- [ ] Criar frontend React completo
- [ ] Suportar streaming de respostas
- [ ] Implementar workflows com múltiplos passos

## ⚠️ Notas Importantes

1. **Java 21 é mandatório** - Set `JAVA_HOME=C:\Program Files\Java\jdk-21.0.10+7`
2. **Spring AI não é usado** - Usamos RestTemplate direto com Gemini API (evita dependency hell)
3. **Tools são simulados** - Demonstram o conceito; MCP reais virão depois
4. **API Key do Gemini** - Obtenha em https://aistudio.google.com
5. **CORS habilitado** - Frontend pode fazer requests da mesma máquina

## 🐛 Troubleshooting

**Porta 8080 em uso:**
```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Sem resposta do Gemini:**
- Verificar API key: `$env:GEMINI_API_KEY`
- Verificar conexão com internet
- Usar `test-key` para ver structure da resposta (sem gerar tokens)

**Maven cache corrompido:**
```bash
rm -r C:\Users\shs_2\.m2\repository
mvn clean package -DskipTests
```

## 📝 Leitura Recomendada

- [Gemini API Docs](https://ai.google.dev/tutorials/chat_quickstart)
- [Spring Boot 3.3](https://spring.io/projects/spring-boot)
- [Java 21 Features](https://www.oracle.com/java/technologies/javase/21-relnotes.html)

---

**Projeto Base Concluído! 🎉**

Próxima fase: Integração com MCPs reais e persistência.
