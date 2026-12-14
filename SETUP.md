# OpenOps AI - Setup Rápido

## ✅ O que foi implementado

MVP base do OpenOps AI com **Tool Calling** funcional:
- **Spring Boot 3.3.0** + **Java 21**
- **OpenAI API** (GPT-4o-mini)
- **5 Tools Simulados** (Repository, Git, Filesystem, CodeSearch, Dependency)
- **Frontend Web** (HTML/CSS/JS)

## 🚀 Como começar

### 1. Clonar e Configurar

```bash
git clone https://github.com/SergioHs/OpenOpsAI.git
cd spring-ai-demo

# Copiar template de configuração
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

### 2. Adicionar sua API Key

Edite `src/main/resources/application.properties` e substitua:

```properties
openai.api.key=sk-proj-sua-chave-aqui
```

Obtenha sua chave em: https://platform.openai.com/api-keys

### 3. Build e Run

```bash
mvn clean package -DskipTests
java -jar target/spring-ai-demo-0.0.1-SNAPSHOT.jar
```

**Ou execute o script:**

```bash
# Windows
.\run.bat

# Linux/Mac
./run.sh
```

### 4. Testar

Acesse:
- **Frontend**: http://localhost:8080/demo.html
- **API**: http://localhost:8080/api/chat

## 📡 Teste Rápido com curl/PowerShell

```powershell
$json = @{"message"="repository info"} | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8080/api/chat" `
  -Method POST -ContentType "application/json" -Body $json
```

## 🧪 Keywords para Acionar Tools

| Keyword | Tool |
|---------|------|
| `repositório`, `repository` | repository_info |
| `git`, `commit` | git_command |
| `arquivo`, `file` | filesystem_read |
| `código`, `search`, `buscar` | code_search |
| `dependência`, `dependency` | dependency_analyzer |

**Exemplo:** "Show repository info and check git commits" → ambos os tools executam

## 📂 Estrutura

```
src/main/java/spring/ai/example/spring_ai_demo/
├── config/           # RestTemplate, CORS
├── controller/       # API endpoints
├── service/          # OpenAI, Tools
├── dto/              # DTOs
└── SpringAiDemoApplication.java
```

## ⚙️ Configuração

**Arquivo:** `src/main/resources/application.properties`

```properties
spring.application.name=openops-ai
openai.model=gpt-4o-mini                    # Mudar modelo aqui
openai.api.key=sk-proj-...                  # Sua chave
server.port=8080
spring.web.cors.allowed-origins=*
```

## 🔮 Próximos Passos

- [ ] MCPs reais (GitHub, Git, Filesystem)
- [ ] PostgreSQL + pgvector
- [ ] Redis cache
- [ ] Observability (Prometheus, Jaeger)
- [ ] Frontend React
- [ ] Streaming de respostas

## ⚠️ Requisitos

- **Java 21** (mandatório)
- Maven 3.8+
- OpenAI API key

## 🐛 Troubleshooting

**Porta 8080 em uso:**
```powershell
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**API Key inválida:**
- Verificar `application.properties`
- Testar chave em https://platform.openai.com/account/api-keys

**Maven cache corrompido:**
```bash
rm -r ~/.m2/repository  # Linux/Mac
rmdir /s %USERPROFILE%\.m2\repository  # Windows
mvn clean package -DskipTests
```

---

**Pronto! 🎉** Projeto em pé com tool calling funcional.

