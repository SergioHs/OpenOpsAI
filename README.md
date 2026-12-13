# OpenOps AI

Assistente de operações com API de chat em Spring Boot, Spring AI e Gemini. A aplicação também demonstra cinco ferramentas simuladas, acionadas por palavras-chave; elas não executam comandos reais nem acessam repositórios externos.

## Requisitos

- JDK 21
- Chave da Gemini API criada no [Google AI Studio](https://aistudio.google.com/)

## Configuração e execução

Defina a chave no ambiente do terminal. Não grave a chave em arquivos versionados.

```powershell
$env:GOOGLE_API_KEY = "sua-chave"
.\mvnw.cmd spring-boot:run
```

No macOS/Linux:

```bash
export GOOGLE_API_KEY="sua-chave"
./mvnw spring-boot:run
```

A aplicação inicia em `http://localhost:8080`. A interface de chat está em `/demo.html`; a API recebe `POST /api/chat`:

```json
{"message":"Mostre informações do repositório e os commits recentes"}
```

A resposta contém `response` e `tool_calls`. O modelo e a chave são configurados em `src/main/resources/application.properties`; o padrão é `gemini-2.5-flash` e a chave vem da variável `GOOGLE_API_KEY`.

## Implementação atual

- `ChatController` identifica ferramentas por palavras-chave, constrói o contexto e encaminha a solicitação.
- `ToolService` retorna dados de demonstração fixos; não representa chamadas reais ao Git, filesystem, GitHub ou analisadores de dependências.
- `GeminiService` envia a conversa usando `ChatClient` do Spring AI.
- `src/main/resources/static/demo.html` fornece uma interface simples para a API.

Use apenas mensagens de demonstração: as ferramentas atuais não leem nem alteram o ambiente.
