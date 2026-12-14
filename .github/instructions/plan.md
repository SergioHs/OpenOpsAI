# OpenOps AI - Plano de Implementação Acadêmica (Docker Containerizado)

## Visão Geral
OpenOps AI é um assistente agentic de operações que integra Spring Boot, Spring AI, servidores MCP e RAG para análise e relatórios de operações do mundo real. Este é um projeto acadêmico estruturado em 3 aulas com pressupostos.

**Ambiente**: Containerização completa com Docker & Docker Compose (dev, test, prod)

## Estrutura de Aprendizado

### ✅ FEITO: Fundação Inicial
- Estrutura do projeto Spring Boot 3.3.0 (Java 21)
- Build Maven configurado
- App React frontend inicializado
- Projeto organizado com estrutura de pacotes

### Pressupostos/Fundação (6 tarefas)
Setup com Docker: Docker Compose stack, PostgreSQL 15 container, Redis container, Flyway migrations, entidades JPA, Actuator metrics
- ✅ Estrutura do projeto Spring Boot (já existe)
- ✅ Setup Maven (já existe)
- TODO: Dockerfile backend, docker-compose.yml, PostgreSQL container, Redis container, Flyway migrations, entidades JPA, Actuator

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

## Pressupostos/Fundação (6 tarefas)

**Setup com Docker & Docker Compose**: Infraestrutura containerizada pronta para dev/test/prod

### PENDENTES
- [ ] **pressupostos-docker-setup** - Dockerfile e Multi-stage Build para Backend
  - Criar Dockerfile com Java 21, Maven build, Spring Boot app optimizado para container
  - Usar multi-stage build: builder stage (Maven) + runtime stage (JRE mínima)
  - Configurar health check e sinais de graceful shutdown

- [ ] **pressupostos-docker-compose** - docker-compose.yml para Ambiente Integrado
  - Orquestrar containers: backend (Spring Boot), PostgreSQL 15, Redis (opcional), pgAdmin
  - Volumes persistentes para dados PostgreSQL, volumes de configuração
  - Networks isoladas, variáveis de ambiente por serviço
  - Profiles: dev (com hot-reload), test (testcontainers), prod
  - *Depende de: pressupostos-docker-setup*

- [ ] **pressupostos-container-postgres** - PostgreSQL 15 com pgvector em Container
  - Imagem PostgreSQL 15 oficial, instalação de extensão pgvector via init script
  - Volumes: pgdata para persistência, scripts SQL de inicialização
  - Configuração de máquina para dev, tunning básico
  - *Depende de: pressupostos-docker-compose*

- [ ] **pressupostos-migrations** - Schema do banco e Flyway migrations
  - Configurar Flyway para versionamento de schema dentro do container, criar migration inicial com tabelas de auditoria
  - Script de inicialização PostgreSQL com extensões
  - *Depende de: pressupostos-container-postgres*

- [ ] **pressupostos-entidades-jpa** - Entidades base e repositórios JPA
  - Definir entidades centrais: Execution, AuditLog, Document com relacionamentos e repositórios

- [ ] **pressupostos-actuator** - Spring Actuator e métricas baseline
  - Configurar endpoints do Actuator e Micrometer para monitoramento
  - Expor métricas em Prometheus format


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
  - *Depende de: pressupostos-docker-compose*

- [ ] **aula1-mcp-config** - Módulo de Configuração do Cliente MCP
  - Implementar factory de cliente MCP baseado em Spring com gerenciamento de lifecycle e registro de tools
  - Configuração via environment variables em container
  - *Depende de: pressupostos-actuator*

- [ ] **aula1-mcp-github** - Integração do Servidor MCP GitHub
  - Integrar GitHub MCP: operações de repositório, issues, PRs com contexto de segurança e tratamento de erros
  - *Depende de: aula1-mcp-config*

- [ ] **aula1-mcp-git** - Integração do Servidor MCP Git
  - Integrar Git MCP: histórico de commits local, inspeção de branches, operações de diff
  - Usar volume Docker para acessar repositório host
  - *Depende de: aula1-mcp-config*

- [ ] **aula1-mcp-filesystem** - Integração do Servidor MCP Filesystem
  - Integrar Filesystem MCP com restrições rigorosas de caminho e controles de permissão
  - Trabalhar com volumes Docker montados no container
  - *Depende de: aula1-mcp-config*

#### RAG & LLM (5 tarefas)
- [ ] **aula1-rag-teoria** - Conceitos de Arquitetura RAG & Retrieval
  - Estudar padrões RAG: chunking de documentos, estratégias de retrieval, context injection, source attribution

- [ ] **aula1-rag-gemini-config** - Integração Gemini API com Spring AI
  - Configurar Google AI SDK, cliente Gemini do Spring AI, gerenciamento de chaves API via secrets Docker
  - Abstração de provider com suporte a múltiplos LLMs
  - *Depende de: pressupostos-actuator*

- [ ] **aula1-rag-entidade-documento** - Entidade de Armazenamento de Documentos & Repositório
  - Criar entidade Document (content, source, metadata) com repositório JPA e métodos de busca
  - *Depende de: pressupostos-entidades-jpa, pressupostos-container-postgres*

- [ ] **aula1-rag-busca-simples** - Busca de Documentos por Keyword Simples
  - Implementar retrieval básico baseado em SQL para construir contexto RAG
  - *Depende de: aula1-rag-entidade-documento, pressupostos-container-postgres*

#### Frontend & Deployment Mínimo (1 tarefa)
- [ ] **aula1-frontend-basico** - Interface de Chat React Básica (Extra)
  - Criar UI de chat mínima com entrada de mensagens e display, conectar ao stub da API backend
  - Container NGINX para servir frontend (opcional multi-container)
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
  - Cache de embeddings usando Redis container
  - *Depende de: aula1-rag-gemini-config*

- [ ] **aula2-schema-pgvector** - Schema pgvector: Embeddings de Documentos
  - Adicionar coluna vetorial na tabela Document, criar índices para busca por similaridade
  - Migration Flyway com suporte a pgvector
  - *Depende de: pressupostos-container-postgres*

- [ ] **aula2-busca-semantica** - Busca Semântica com pgvector
  - Implementar busca por similaridade vetorial (distância coseno) no repositório para retrieval de contexto RAG
  - *Depende de: aula2-schema-pgvector, pressupostos-container-postgres*

- [ ] **aula2-ingestao-documentos** - Pipeline de Ingestão de Documentos
  - Construir endpoint de API para upload de documentos, extração de texto, geração de embeddings, armazenamento em DB
  - Processamento assíncrono com suporte a batch dentro do container
  - *Depende de: aula2-servico-embedding, aula2-busca-semantica, pressupostos-container-postgres*

#### RAG & Agentes (3 tarefas)
- [ ] **aula2-rag-com-vetores** - Geração de Contexto RAG com Busca Vetorial
  - Aprimorar RAG para usar busca semântica em vez de keyword matching, injetar documentos relevantes em prompts
  - *Depende de: aula2-ingestao-documentos*

- [ ] **aula2-agente-basico** - Orquestração Básica de Agentes com LLM
  - Implementar loop de agente simples: parse request -> retrieve contexto -> chamar LLM -> formatar resposta
  - Logging estruturado em container com stdout/stderr
  - *Depende de: aula2-rag-com-vetores*

- [ ] **aula2-log-tools** - Logging de Chamadas de Tools & Observabilidade
  - Registrar todas as invocações de tools do LLM, requisições de embeddings, e queries de busca vetorial
  - Integração com logs centralizados Docker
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
  - Executar dentro do container com Maven

- [ ] **aula3-testes-integracao** - Testes de Integração com Testcontainers
  - Construir testes para PostgreSQL, pgvector, mocks MCP, workflows end-to-end de agentes
  - Usar Testcontainers Docker para provisionar ambientes de teste isolados
  - *Depende de: aula3-testes-unitarios*

- [ ] **aula3-ci-cd-basico** - CI/CD Pipeline Básico (GitHub Actions) (Extra)
  - Criar workflow para build Docker, test, lint, gerar relatórios de cobertura de testes
  - Push automático de imagem Docker para registry (Docker Hub / GHCR)
  - *Depende de: aula3-testes-integracao*

- [ ] **aula3-kubernetes-deployment** - Deploy em Kubernetes (Extra)
  - Criar Helm charts ou Kustomize templates para deploy da stack no K8s
  - Manifests para backend, PostgreSQL, Redis com resource limits e health checks
  - *Depende de: aula3-ci-cd-basico*

- [ ] **aula3-guia-deployment** - Guia de Setup com Docker & Docker Compose (Extra)
  - Documentar como rodar `docker-compose up`, configurar variáveis de ambiente, volume mounts
  - Scripts de inicialização, troubleshooting de containers, debugging
  - *Depende de: aula3-kubernetes-deployment*

---

## Resumo de Dependências

```
Pressupostos (6) ← Docker stack base
├── Aula 1 (11): MCP + RAG
├── Aula 2 (10): Bancos Vetoriais + Embeddings
└── Aula 3 (12): Avaliação + Observabilidade
```

**Total: 41 tarefas acadêmicas (removidos 2 itens já feitos, adicionados 3 tarefas Docker)**

---

## Princípios Chave

✓ **MCP-first**: Usar servidores MCP externos para integração  
✓ **Baseado em Evidência**: Distinguir fatos recuperados de interpretação do modelo  
✓ **Observável**: Logging de ferramentas, métricas, custos  
✓ **Testável**: Testes unitários, integrados, end-to-end  
✓ **Containerizado**: Docker & Docker Compose para dev, test, prod  
✓ **Educacional**: Conceitos teóricos + implementação prática

---

## Arquitetura Docker

```yaml
Services:
  - backend (Spring Boot 21 + Java JRE 21-slim)
  - postgresql (15-alpine com pgvector)
  - redis (alpine, opcional)
  - pgadmin (ferramentas de debug, opcional)
  - frontend (NGINX, opcional)
  
Volumes:
  - pgdata (persistência PostgreSQL)
  - redis-data (persistência Redis)
  
Networks:
  - openops-network (isolada)
  
Profiles:
  - dev (hot-reload, pgadmin incluído)
  - test (Testcontainers)
  - prod (slim images, secrets, logging centralizado)
```

---

## Checklist de Setup com Docker

**Antes de Começar:**
- [ ] Docker Desktop (Windows/Mac) ou Docker + Docker Compose (Linux) instalados
- [ ] Git instalado ✅
- [ ] Chave Gemini API em variável de ambiente (ou .env)
- [ ] 4GB RAM disponível para containers

**Quick Start:**
```bash
# Clone
git clone https://github.com/SergioHs/OpenOpsAI.git
cd spring-ai-demo

# Copiar env template
cp .env.example .env

# Start containers
docker-compose up -d

# Verificar status
docker-compose ps

# Logs
docker-compose logs -f backend
```

---

## Métricas de Sucesso por Aula

### Pressupostos Docker ✓
- Docker Compose stack levanta sem erros
- PostgreSQL container com pgvector pronto
- Backend container conecta ao DB e passa health check
- Migrations Flyway executam automaticamente

### Aula 1 ✓
- Sistema consegue recuperar documentos por keyword (via container)
- Clients MCP funcionam com GitHub, Git, Filesystem
- Gemini API integrado (secrets via env/secrets Docker) e gerando respostas
- API respondendo em http://localhost:8080

### Aula 2 ✓
- Embeddings gerados corretamente (com cache Redis container)
- Busca semântica funcionando em pgvector
- Agente básico orquestrando MCP + RAG + LLM
- Logs estruturados em stdout/stderr container

### Aula 3 ✓
- Métricas de performance coletadas (Prometheus format em /actuator/metrics)
- Testes unitários e de integração rodam em CI (GitHub Actions com Docker build)
- Rastreamento distribuído com OpenTelemetry visível
- Custos calculados e reportados
- Imagem Docker publada em registry (GHCR/Docker Hub)
- Deploy em Kubernetes com Helm charts funcionando
