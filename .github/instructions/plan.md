# OpenOps AI - Plano de Implementação Acadêmica (Local - Sem Docker)

## Visão Geral
OpenOps AI é um assistente agentic de operações que integra Spring Boot, Spring AI, servidores MCP e RAG para análise e relatórios de operações do mundo real. Este é um projeto acadêmico estruturado em 3 aulas com pressupostos.

**Ambiente**: Instalação local na máquina hospedeira (sem Docker)

## Estrutura de Aprendizado

### ✅ DONE: Fundação Inicial
- Spring Boot 3.3.0 project structure (Java 21)
- Maven build configured
- Frontend React app initialized
- Project organized with package structure

### Pressupostos/Fundação (5 todos)
Setup local: PostgreSQL 15, Redis (opcional), Flyway migrations, JPA entities, Actuator metrics
- ✅ Spring Boot project structure (já existe)
- ✅ Maven setup (já existe)
- TODO: PostgreSQL, Redis, Flyway migrations, JPA entities, Actuator

### Aula 1: MCP & RAG (11 todos)
**Conceitos**: Arquitetura MCP, integração Spring, RAG (retrieval, context, generation)
**Prático**: Clientes MCP (GitHub, Git, Filesystem), busca por keyword, Gemini API

### Aula 2: Vector Databases & Embeddings (10 todos)
**Conceitos**: Embeddings, similarity search, armazenamento vetorial
**Prático**: Serviço de embeddings, pgvector schema, busca semântica, ingestão de documentos, agente básico

### Aula 3: Evaluation & Observabilidade (12 todos)
**Conceitos**: Métricas de avaliação de agentes, rastreamento distribuído, testing
**Prático**: Tracking de execuções, OpenTelemetry, cost tracking, testes integrados, CI/CD

---

## Pressupostos/Fundação (5 todos)

**Setup Local**: Apenas itens não existentes ainda

### PENDING
- [ ] **pressupostos-install-postgres** - Install PostgreSQL 15 locally
  - Download and install PostgreSQL 15 on host machine, configure pgvector extension, create database and schema
  - Install pgvector: `CREATE EXTENSION vector;`

- [ ] **pressupostos-install-redis** - Install Redis locally (optional)
  - Download and install Redis for caching (not strictly required for MVP)
  - Configure port and persistence if needed

- [ ] **pressupostos-migrations** - Database schema and Flyway migrations
  - Set up Flyway for schema versioning, create initial migration with audit tables
  - *Depends on: pressupostos-install-postgres*

- [ ] **pressupostos-entity-models** - Base entity models and JPA repositories
  - Define core entities: Execution, AuditLog, Document with relationships and repositories

- [ ] **pressupostos-actuator** - Spring Actuator and baseline metrics
  - Configure Actuator endpoints and Micrometer for monitoring

---

## Aula 1: MCP & RAG (11 todos)

**Objetivos de Aprendizado**:
- Entender arquitetura e protocolo MCP
- Integrar clientes MCP em Spring Boot
- Compreender padrões RAG: retrieval, context injection, generation
- Configurar LLM com Gemini API

### PENDING

#### MCP & Integração Spring (5 todos)
- [ ] **aula1-mcp-theory** - MCP Architecture & Protocol Concepts
  - Study MCP specification: resource types, tools, resources, prompts; design patterns for client-server integration
  - *Depends on: pressupostos-install-postgres*

- [ ] **aula1-mcp-config** - MCP Client Configuration Module
  - Implement Spring-based MCP client factory with lifecycle management and tool registration
  - *Depends on: pressupostos-actuator*

- [ ] **aula1-mcp-github** - GitHub MCP Server Integration
  - Integrate GitHub MCP: repository operations, issues, PRs with security context and error handling
  - *Depends on: aula1-mcp-config*

- [ ] **aula1-mcp-git** - Git MCP Server Integration
  - Integrate Git MCP: local commit history, branch inspection, diff operations
  - *Depends on: aula1-mcp-config*

- [ ] **aula1-mcp-filesystem** - Filesystem MCP Server Integration
  - Integrate Filesystem MCP with strict path restrictions and permission controls
  - *Depends on: aula1-mcp-config*

#### RAG & LLM (5 todos)
- [ ] **aula1-rag-theory** - RAG Architecture & Retrieval Concepts
  - Study RAG patterns: document chunking, retrieval strategies, context injection, source attribution

- [ ] **aula1-rag-gemini-config** - Gemini API Integration with Spring AI
  - Configure Google AI SDK, Spring AI Gemini client, API key management, provider abstraction
  - *Depends on: pressupostos-actuator*

- [ ] **aula1-rag-document-entity** - Document Storage Entity & Repository
  - Create Document entity (content, source, metadata) with JPA repository and finder methods
  - *Depends on: pressupostos-entity-models, pressupostos-install-postgres*

- [ ] **aula1-rag-simple-search** - Simple Keyword-based Document Search
  - Implement basic SQL-based document retrieval for RAG context building
  - *Depends on: aula1-rag-document-entity, pressupostos-install-postgres*

#### Frontend & Deployment Mínimo (1 todo)
- [ ] **aula1-frontend-basic** - Basic React Chat Interface (Extra)
  - Create minimal chat UI with message input and display, connect to backend API stub
  - *Depends on: aula1-rag-gemini-config*

---

## Aula 2: Vector Databases & Embeddings (10 todos)

**Objetivos de Aprendizado**:
- Compreender embeddings e representações vetoriais
- Implementar busca semântica com pgvector
- Integrar embeddings do Gemini
- Construir agente básico com LLM

### PENDING

#### Vector Databases & Embeddings (5 todos)
- [ ] **aula2-embeddings-theory** - Embeddings & Vector Similarity Theory
  - Study embedding models, dimensionality, similarity metrics (cosine, euclidean), vector operations

- [ ] **aula2-embedding-service** - Vector Embedding Service with Gemini
  - Implement embedding generation using Google Gemini embedding API, batch processing
  - *Depends on: aula1-rag-gemini-config*

- [ ] **aula2-pgvector-schema** - pgvector Schema: Document Embeddings
  - Add vector column to Document table, create indexes for similarity search
  - *Depends on: pressupostos-install-postgres*

- [ ] **aula2-semantic-search** - Semantic Search with pgvector
  - Implement vector similarity search (cosine distance) in repository for RAG context retrieval
  - *Depends on: aula2-pgvector-schema, pressupostos-install-postgres*

- [ ] **aula2-document-ingestion** - Document Ingestion Pipeline
  - Build API endpoint to upload documents, extract text, generate embeddings, store in DB
  - *Depends on: aula2-embedding-service, aula2-semantic-search, pressupostos-install-postgres*

#### RAG & Agentes (3 todos)
- [ ] **aula2-rag-with-vectors** - RAG Context Generation with Vector Search
  - Enhance RAG to use semantic search instead of keyword matching, inject relevant documents into prompts
  - *Depends on: aula2-document-ingestion*

- [ ] **aula2-agent-basics** - Basic Agent Orchestration with LLM
  - Implement simple agent loop: parse request -> retrieve context -> call LLM -> format response
  - *Depends on: aula2-rag-with-vectors*

- [ ] **aula2-tool-logging** - Tool Call Logging & Observability
  - Log all LLM tool invocations, embeddings requests, and vector search queries
  - *Depends on: aula1-mcp-github*

#### Frontend & Deployment Mínimo (2 todos)
- [ ] **aula2-frontend-upload** - Document Upload UI (Extra)
  - Add file upload component to React frontend, show ingestion progress and status
  - *Depends on: aula1-frontend-basic*

---

## Aula 3: Evaluation & Observabilidade (12 todos)

**Objetivos de Aprendizado**:
- Definir métricas de avaliação para agentes
- Implementar observabilidade com OpenTelemetry
- Rastreamento de custos e performance
- Testes integrados e CI/CD

### PENDING

#### Avaliação de Agentes (4 todos)
- [ ] **aula3-agent-eval-theory** - Agent Evaluation Framework Theory
  - Study metrics: accuracy, latency, cost, hallucination rate, citation quality, tool effectiveness
  - *Depends on: aula2-agent-basics*

- [ ] **aula3-execution-tracking** - Execution Tracking & Step Logging
  - Store execution history with steps, timestamps, tool calls, and LLM responses in database
  - *Depends on: aula2-agent-basics*

- [ ] **aula3-agent-metrics-collection** - Agent Performance Metrics
  - Collect latency, token usage, cost per execution, tool success rates
  - *Depends on: aula3-execution-tracking*

- [ ] **aula3-eval-framework** - Evaluation Framework: Metrics & Reports
  - Build service to analyze executions: calculate metrics, generate performance reports with evidence
  - *Depends on: aula3-agent-metrics-collection*

#### Observabilidade & Tracing (3 todos)
- [ ] **aula3-otel-setup** - OpenTelemetry Integration
  - Configure OTEL SDK, instrument Spring Boot, collect traces for agent workflows
  - *Depends on: pressupostos-actuator*

- [ ] **aula3-distributed-tracing** - Distributed Tracing for Agent Calls
  - Implement trace propagation across MCP calls, embeddings, LLM requests
  - *Depends on: aula3-otel-setup*

- [ ] **aula3-cost-tracking** - Cost Tracking for Gemini API
  - Calculate costs based on input/output tokens, store in audit log
  - *Depends on: aula2-embedding-service*

#### Testes & Deployment (5 todos)
- [ ] **aula3-unit-tests** - Unit Tests (JUnit 5)
  - Write tests for RAG, embedding service, vector search, agent logic
  - *Depends on: aula2-semantic-search*

- [ ] **aula3-integration-tests** - Integration Tests with Testcontainers
  - Build tests for PostgreSQL, pgvector, MCP mocks, end-to-end agent workflows
  - *Depends on: aula3-unit-tests*

- [ ] **aula3-ci-cd-basics** - CI/CD Pipeline Basics (GitHub Actions) (Extra)
  - Create workflow for build, test, lint, generate test coverage reports
  - *Depends on: aula3-integration-tests*

- [ ] **aula3-deployment-guide** - Local Setup Guide & Environment Configuration (Extra)
  - Document how to set up PostgreSQL locally, Maven config, IDE setup, run application
  - *Depends on: aula3-ci-cd-basics*

---

## Resumo de Dependências

\\\
Pressupostos (5) ← cleaned up, only new items
├── Aula 1 (11): MCP + RAG basics
├── Aula 2 (10): Vector DBs + Embeddings
└── Aula 3 (12): Evaluation + Observability
\\\

**Total: 40 todos acadêmicos (removidos 2 itens já feitos)**

---

## Princípios Chave

✓ **MCP-first**: Usar servidores MCP externos para integração  
✓ **Evidence-based**: Distinguir fatos recuperados de interpretação do modelo  
✓ **Observable**: Logging de ferramentas, métricas, custos  
✓ **Testable**: Testes unitários, integrados, end-to-end  
✓ **Local Development**: PostgreSQL, Redis, Spring Boot rodando na máquina  
✓ **Educacional**: Conceitos teóricos + implementação prática

---

## Setup Local Checklist

**Antes de Começar:**
- [ ] Java 17+ instalado ✅ (Java 21 no pom.xml)
- [ ] Maven 3.8+ instalado ✅ (Maven wrapper pronto)
- [ ] PostgreSQL 15 instalado com extensão pgvector (TODO)
- [ ] Redis instalado (opcional, para MVP não é obrigatório)
- [ ] Gemini API key configurada em variável de ambiente

---

## Métricas de Sucesso por Aula

### Aula 1 ✓
- Sistema pode recuperar documentos por keyword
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
