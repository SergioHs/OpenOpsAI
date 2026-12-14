# OpenOps AI - Plano de Implementação Acadêmica (Local - Sem Docker)

## Visão Geral
OpenOps AI é um assistente agentic de operações que integra Spring Boot, Spring AI, servidores MCP e RAG para análise e relatórios de operações do mundo real. Este é um projeto acadêmico estruturado em 3 aulas com pressupostos.

**Ambiente**: Instalação local na máquina hospedeira (sem Docker)

## Estrutura de Aprendizado

### ✅ FEITO: Fundação Inicial
- Estrutura do projeto Spring Boot 3.3.0 (Java 21)
- Build Maven configurado
- App React frontend inicializado
- Projeto organizado com estrutura de pacotes

### Pressupostos/Fundação (5 tarefas)
Setup local: PostgreSQL 15, Redis (opcional), Flyway migrations, entidades JPA, Actuator metrics
- ✅ Estrutura do projeto Spring Boot (já existe)
- ✅ Setup Maven (já existe)
- TODO: PostgreSQL, Redis, Flyway migrations, entidades JPA, Actuator

### Aula 1: MCP & RAG (11 tarefas)
**Conceitos**: Arquitetura MCP, integração Spring, RAG (retrieval, context injection, geração)
**Prático**: Clientes MCP (GitHub, Git, Filesystem), busca por keyword, Gemini API

### Aula 2: Bancos Vetoriais & Embeddings (10 tarefas)
**Conceitos**: Embeddings, busca por similaridade, armazenamento vetorial
**Prático**: Serviço de embeddings, schema pgvector, busca semântica, ingestão de documentos, agente básico

### Aula 3: Avaliação & Observabilidade (12 tarefas)
**Conceitos**: Métricas de avaliação de agentes, rastreamento distribuído, testing
**Prático**: Rastreamento de execuções, OpenTelemetry, cost tracking, testes integrados, CI/CD

---

## Pressupostos/Fundação (5 tarefas)

**Setup Local**: Apenas itens não existentes ainda

### PENDENTES
- [ ] **pressupostos-instalar-postgres** - Instalar PostgreSQL 15 localmente
  - Baixar e instalar PostgreSQL 15 na máquina hospedeira, configurar extensão pgvector, criar banco e schema
  - Instalar pgvector: \CREATE EXTENSION vector;\

- [ ] **pressupostos-instalar-redis** - Instalar Redis localmente (opcional)
  - Baixar e instalar Redis para cache (não é obrigatório para MVP)
  - Configurar porta e persistência se necessário

- [ ] **pressupostos-migrations** - Schema do banco e Flyway migrations
  - Configurar Flyway para versionamento de schema, criar migration inicial com tabelas de auditoria
  - *Depende de: pressupostos-instalar-postgres*

- [ ] **pressupostos-entidades-jpa** - Entidades base e repositórios JPA
  - Definir entidades centrais: Execution, AuditLog, Document com relacionamentos e repositórios

- [ ] **pressupostos-actuator** - Spring Actuator e métricas baseline
  - Configurar endpoints do Actuator e Micrometer para monitoramento

---

## Aula 1: MCP & RAG (11 tarefas)

**Objetivos de Aprendizado**:
- Entender arquitetura e protocolo MCP
- Integrar clientes MCP em Spring Boot
- Compreender padrões RAG: retrieval, context injection, geração
- Configurar LLM com Gemini API

### PENDENTES

#### MCP & Integração Spring (5 tarefas)
- [ ] **aula1-mcp-teoria** - Conceitos de Arquitetura e Protocolo MCP
  - Estudar especificação MCP: tipos de recursos, tools, resources, prompts; design patterns para integração cliente-servidor
  - *Depende de: pressupostos-instalar-postgres*

- [ ] **aula1-mcp-config** - Módulo de Configuração do Cliente MCP
  - Implementar factory de cliente MCP baseado em Spring com gerenciamento de lifecycle e registro de tools
  - *Depende de: pressupostos-actuator*

- [ ] **aula1-mcp-github** - Integração do Servidor MCP GitHub
  - Integrar GitHub MCP: operações de repositório, issues, PRs com contexto de segurança e tratamento de erros
  - *Depende de: aula1-mcp-config*

- [ ] **aula1-mcp-git** - Integração do Servidor MCP Git
  - Integrar Git MCP: histórico de commits local, inspeção de branches, operações de diff
  - *Depende de: aula1-mcp-config*

- [ ] **aula1-mcp-filesystem** - Integração do Servidor MCP Filesystem
  - Integrar Filesystem MCP com restrições rigorosas de caminho e controles de permissão
  - *Depende de: aula1-mcp-config*

#### RAG & LLM (5 tarefas)
- [ ] **aula1-rag-teoria** - Conceitos de Arquitetura RAG & Retrieval
  - Estudar padrões RAG: chunking de documentos, estratégias de retrieval, context injection, source attribution

- [ ] **aula1-rag-gemini-config** - Integração Gemini API com Spring AI
  - Configurar Google AI SDK, cliente Gemini do Spring AI, gerenciamento de chaves API, abstração de provider
  - *Depende de: pressupostos-actuator*

- [ ] **aula1-rag-entidade-documento** - Entidade de Armazenamento de Documentos & Repositório
  - Criar entidade Document (content, source, metadata) com repositório JPA e métodos de busca
  - *Depende de: pressupostos-entidades-jpa, pressupostos-instalar-postgres*

- [ ] **aula1-rag-busca-simples** - Busca de Documentos por Keyword Simples
  - Implementar retrieval básico baseado em SQL para construir contexto RAG
  - *Depende de: aula1-rag-entidade-documento, pressupostos-instalar-postgres*

#### Frontend & Deployment Mínimo (1 tarefa)
- [ ] **aula1-frontend-basico** - Interface de Chat React Básica (Extra)
  - Criar UI de chat mínima com entrada de mensagens e display, conectar ao stub da API backend
  - *Depende de: aula1-rag-gemini-config*

---

## Aula 2: Bancos Vetoriais & Embeddings (10 tarefas)

**Objetivos de Aprendizado**:
- Compreender embeddings e representações vetoriais
- Implementar busca semântica com pgvector
- Integrar embeddings do Gemini
- Construir agente básico com LLM

### PENDENTES

#### Bancos Vetoriais & Embeddings (5 tarefas)
- [ ] **aula2-embeddings-teoria** - Teoria de Embeddings & Similaridade Vetorial
  - Estudar modelos de embedding, dimensionalidade, métricas de similaridade (coseno, euclidiana), operações vetoriais

- [ ] **aula2-servico-embedding** - Serviço de Embedding Vetorial com Gemini
  - Implementar geração de embeddings usando Google Gemini embedding API, processamento em batch
  - *Depende de: aula1-rag-gemini-config*

- [ ] **aula2-schema-pgvector** - Schema pgvector: Embeddings de Documentos
  - Adicionar coluna vetorial na tabela Document, criar índices para busca por similaridade
  - *Depende de: pressupostos-instalar-postgres*

- [ ] **aula2-busca-semantica** - Busca Semântica com pgvector
  - Implementar busca por similaridade vetorial (distância coseno) no repositório para retrieval de contexto RAG
  - *Depende de: aula2-schema-pgvector, pressupostos-instalar-postgres*

- [ ] **aula2-ingestao-documentos** - Pipeline de Ingestão de Documentos
  - Construir endpoint de API para upload de documentos, extração de texto, geração de embeddings, armazenamento em DB
  - *Depende de: aula2-servico-embedding, aula2-busca-semantica, pressupostos-instalar-postgres*

#### RAG & Agentes (3 tarefas)
- [ ] **aula2-rag-com-vetores** - Geração de Contexto RAG com Busca Vetorial
  - Aprimorar RAG para usar busca semântica em vez de keyword matching, injetar documentos relevantes em prompts
  - *Depende de: aula2-ingestao-documentos*

- [ ] **aula2-agente-basico** - Orquestração Básica de Agentes com LLM
  - Implementar loop de agente simples: parse request -> retrieve contexto -> chamar LLM -> formatar resposta
  - *Depende de: aula2-rag-com-vetores*

- [ ] **aula2-log-tools** - Logging de Chamadas de Tools & Observabilidade
  - Registrar todas as invocações de tools do LLM, requisições de embeddings, e queries de busca vetorial
  - *Depende de: aula1-mcp-github*

#### Frontend & Deployment Mínimo (2 tarefas)
- [ ] **aula2-frontend-upload** - UI de Upload de Documentos (Extra)
  - Adicionar componente de upload de arquivo ao frontend React, mostrar progresso e status de ingestão
  - *Depende de: aula1-frontend-basico*

---

## Aula 3: Avaliação & Observabilidade (12 tarefas)

**Objetivos de Aprendizado**:
- Definir métricas de avaliação para agentes
- Implementar observabilidade com OpenTelemetry
- Rastreamento de custos e performance
- Testes integrados e CI/CD

### PENDENTES

#### Avaliação de Agentes (4 tarefas)
- [ ] **aula3-teoria-avaliacao** - Teoria de Framework de Avaliação de Agentes
  - Estudar métricas: accuracy, latência, custo, hallucination rate, qualidade de citações, efetividade de tools
  - *Depende de: aula2-agente-basico*

- [ ] **aula3-rastreamento-execucao** - Rastreamento de Execução & Step Logging
  - Armazenar histórico de execução com steps, timestamps, chamadas de tools, e respostas de LLM em banco
  - *Depende de: aula2-agente-basico*

- [ ] **aula3-coleta-metricas** - Métricas de Performance de Agentes
  - Coletar latência, uso de tokens, custo por execução, taxas de sucesso de tools
  - *Depende de: aula3-rastreamento-execucao*

- [ ] **aula3-framework-eval** - Framework de Avaliação: Métricas & Relatórios
  - Construir serviço para analisar execuções: calcular métricas, gerar relatórios de performance com evidência
  - *Depende de: aula3-coleta-metricas*

#### Observabilidade & Tracing (3 tarefas)
- [ ] **aula3-otel-setup** - Integração OpenTelemetry
  - Configurar SDK OTEL, instrumentar Spring Boot, coletar traces para workflows de agentes
  - *Depende de: pressupostos-actuator*

- [ ] **aula3-distributed-tracing** - Rastreamento Distribuído para Chamadas de Agentes
  - Implementar propagação de traces através de chamadas MCP, embeddings, requisições de LLM
  - *Depende de: aula3-otel-setup*

- [ ] **aula3-rastreamento-custos** - Rastreamento de Custos da Gemini API
  - Calcular custos baseado em tokens de input/output, armazenar em log de auditoria
  - *Depende de: aula2-servico-embedding*

#### Testes & Deployment (5 tarefas)
- [ ] **aula3-testes-unitarios** - Testes Unitários (JUnit 5)
  - Escrever testes para RAG, serviço de embedding, busca vetorial, lógica de agentes
  - *Depende de: aula2-busca-semantica*

- [ ] **aula3-testes-integracao** - Testes de Integração com Testcontainers
  - Construir testes para PostgreSQL, pgvector, mocks MCP, workflows end-to-end de agentes
  - *Depende de: aula3-testes-unitarios*

- [ ] **aula3-ci-cd-basico** - CI/CD Pipeline Básico (GitHub Actions) (Extra)
  - Criar workflow para build, test, lint, gerar relatórios de cobertura de testes
  - *Depende de: aula3-testes-integracao*

- [ ] **aula3-guia-deployment** - Guia de Setup Local & Configuração de Ambiente (Extra)
  - Documentar como configurar PostgreSQL localmente, config Maven, setup de IDE, rodar aplicação
  - *Depende de: aula3-ci-cd-basico*

---

## Resumo de Dependências

\\\
Pressupostos (5) ← limpo, apenas itens novos
├── Aula 1 (11): MCP + RAG
├── Aula 2 (10): Bancos Vetoriais + Embeddings
└── Aula 3 (12): Avaliação + Observabilidade
\\\

**Total: 40 tarefas acadêmicas (removidos 2 itens já feitos)**

---

## Princípios Chave

✓ **MCP-first**: Usar servidores MCP externos para integração  
✓ **Baseado em Evidência**: Distinguir fatos recuperados de interpretação do modelo  
✓ **Observável**: Logging de ferramentas, métricas, custos  
✓ **Testável**: Testes unitários, integrados, end-to-end  
✓ **Desenvolvimento Local**: PostgreSQL, Redis, Spring Boot rodando na máquina  
✓ **Educacional**: Conceitos teóricos + implementação prática

---

## Checklist de Setup Local

**Antes de Começar:**
- [ ] Java 17+ instalado ✅ (Java 21 no pom.xml)
- [ ] Maven 3.8+ instalado ✅ (Maven wrapper pronto)
- [ ] PostgreSQL 15 instalado com extensão pgvector (TODO)
- [ ] Redis instalado (opcional, para MVP não é obrigatório)
- [ ] Chave Gemini API configurada em variável de ambiente

---

## Métricas de Sucesso por Aula

### Aula 1 ✓
- Sistema consegue recuperar documentos por keyword
- Clients MCP funcionam com GitHub, Git, Filesystem
- Gemini API integrado e gerando respostas

### Aula 2 ✓
- Embeddings gerados corretamente
- Busca semântica funcionando
- Agente básico orquestrando MCP + RAG + LLM

### Aula 3 ✓
- Métricas de performance coletadas
- Testes cobrindo fluxos principais
- Rastreamento distribuído visível
- Custos calculados e reportados
