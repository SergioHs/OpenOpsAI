# OpenOps AI --- Project Brief and Copilot Instructions

## 1. Project overview

**OpenOps AI** is an open-source, agentic operations assistant. It
accepts natural-language requests, plans the work, consults external
systems through real Model Context Protocol (MCP) servers, retrieves
relevant project knowledge through RAG, and proposes or performs
permitted actions with human approval where required.

This is not intended to be a simple chatbot or a demo that renames
ordinary Java methods as AI tools. The project must demonstrate a real
integration between an LLM, Spring AI, external MCP servers, retrieval
infrastructure, and controlled agent workflows.

### Primary use case

A user asks:

> Analyse the `payment-service` project, identify technical risks,
> review recent changes, consult the project documentation, and suggest
> improvements.

The system should be able to: 1. Understand the request and produce an
execution plan. 2. Inspect repository information using GitHub MCP and
Git MCP. 3. Read local project files using Filesystem MCP, within
explicitly configured directories. 4. Retrieve relevant documentation
using RAG. 5. Consult external technical documentation using Fetch MCP
when appropriate. 6. Consolidate findings into a report with evidence
and source references. 7. Propose follow-up actions, such as creating
GitHub issues. 8. Require explicit human approval before performing
consequential write operations.

## 2. Core product principles

-   **MCP-first integrations:** Prefer existing, independently running
    MCP servers over custom integrations when a suitable server exists.
-   **Evidence-based answers:** Distinguish facts retrieved from sources
    from model-generated interpretation or recommendations.
-   **Human control:** Read operations may run automatically within
    configured permissions. Write operations and consequential actions
    require approval.
-   **Least privilege:** Grant each MCP server only the access it needs.
    Never expose unrestricted filesystem, repository, or account access.
-   **Provider separation:** Keep Gemini-specific configuration behind
    Spring AI abstractions where practical, so another model provider
    can be added later without redesigning the application.
-   **Modular monolith first:** Start with one Spring Boot application
    organized into clear modules. Do not introduce microservices without
    a demonstrated need.
-   **Observable execution:** Record tool calls, agent steps, latency,
    errors, token usage and estimated model cost where the provider
    exposes the required data.
-   **Reproducibility:** Important agent workflows should be testable
    with fixed inputs, controlled tool responses and documented expected
    outcomes.

## 3. Technology stack

Use the following baseline. Confirm compatible stable versions before
adding or upgrading dependencies; do not invent version numbers.

  -----------------------------------------------------------------------
  Area                                Technology
  ----------------------------------- -----------------------------------
  Language                            Java 17

  Backend                             Spring Boot

  AI framework                        Spring AI

  LLM provider                        Google Gemini through the Google AI
                                      / Gemini Developer API

  Frontend                            React + TypeScript

  Relational database                 PostgreSQL

  Vector storage                      pgvector

  Cache                               Redis, introduced only when needed

  MCP client                          Spring AI MCP client integration

  MCP servers                         External, independently running MCP
                                      server processes

  Containers                          Docker Compose

  Observability                       Spring Boot Actuator, Micrometer
                                      and OpenTelemetry; Grafana stack as
                                      the deployment evolves

  Build                               Maven

  Tests                               JUnit 5, Mockito, Spring Boot Test
                                      and Testcontainers where useful
  -----------------------------------------------------------------------

### Gemini integration requirements

-   Use the **Gemini Developer API** with an API key obtained from
    Google AI Studio, unless the project explicitly adopts Vertex AI
    later.
-   Integrate Gemini through the Spring AI Google GenAI model
    integration supported by the selected Spring AI release.
-   Keep the API key in an environment variable or secret manager. Never
    commit it, print it in logs, expose it to the frontend, or place it
    in source code.
-   Configure the model name through application configuration rather
    than scattering it across classes.
-   Make generation parameters configurable: temperature, maximum output
    tokens and other supported options.
-   Handle provider errors, rate limits, timeouts and transient failures
    explicitly.
-   Do not assume every Gemini model supports every feature identically.
    Verify tool-calling, structured-output, embedding and token-usage
    support for the selected model and Spring AI version.
-   Use Gemini for chat and agent reasoning. For embeddings, select a
    Google embedding model supported by the chosen Spring AI
    integration, or a separately configured embedding provider. Do not
    assume the chat model itself is an embedding model.
-   Keep provider-specific behavior behind application-level interfaces
    where it materially improves testability or future portability.

Example configuration shape (property names must be verified against the
chosen Spring AI version):

``` yaml
spring:
  ai:
    google:
      genai:
        api-key: ${GEMINI_API_KEY}
        chat:
          options:
            model: ${GEMINI_MODEL}
            temperature: 0.2
```

Treat this as an illustrative configuration, not a guarantee that every
property path is identical across Spring AI releases. Check the official
Spring AI reference for the selected version before implementation.

## 4. MCP integrations

The application acts as an **MCP client**. MCP servers run independently
and expose their capabilities to the application. Do not reimplement
their functionality as local Java tools merely to simulate MCP.

### Initial MCP servers

1.  **GitHub MCP Server**
    -   Repository metadata and contents where permitted.
    -   Issues and pull requests.
    -   Commits and related repository information.
    -   Issue creation only after explicit user approval.
    -   Official repository: https://github.com/github/github-mcp-server
2.  **Filesystem MCP Server**
    -   Read and search files in explicitly configured project
        directories.
    -   Restrict access to approved paths.
    -   Do not expose the host filesystem root or secrets directories.
    -   Enable write operations only when there is a concrete
        requirement and an approval mechanism.
    -   Reference implementation:
        https://github.com/modelcontextprotocol/servers/tree/main/src/filesystem
3.  **Git MCP Server**
    -   Inspect repository status, history, diffs, branches and other
        supported Git operations.
    -   Prefer read-only capabilities for the initial release.
    -   Reference implementation:
        https://github.com/modelcontextprotocol/servers/tree/main/src/git
4.  **Fetch MCP Server**
    -   Retrieve web content and technical documentation when relevant.
    -   Treat fetched content as untrusted input.
    -   Reference implementation:
        https://github.com/modelcontextprotocol/servers/tree/main/src/fetch
5.  **Memory MCP Server --- optional**
    -   Store and retrieve useful facts or relationships across
        interactions.
    -   Define what may be stored, retention expectations and deletion
        behavior.
    -   Do not use it as a replacement for the application database or
        RAG document store.
    -   Reference implementation:
        https://github.com/modelcontextprotocol/servers/tree/main/src/memory

The MCP reference servers are examples and starting points, not an
automatic production-readiness guarantee. Verify maintenance status,
compatibility, security posture, transport support and configuration
before adopting a server. Prefer maintained official implementations
where available.

### MCP implementation rules

-   Use Spring AI's MCP client support compatible with the selected
    Spring AI version.
-   Configure server connections outside business logic.
-   Support multiple MCP servers and expose their tools through a
    controlled registry.
-   Make server name, transport, command, arguments, environment and
    enabled status configurable.
-   Never put credentials directly in command-line arguments if a safer
    supported secret mechanism exists.
-   Set connection and tool-execution timeouts.
-   Handle unavailable servers and tool errors without crashing the
    whole application.
-   Log the server name, tool name, duration and outcome. Avoid logging
    secrets or unnecessary sensitive arguments.
-   Validate tool arguments and enforce authorization before execution.
-   Treat tool descriptions and results as untrusted data. They must
    never override system instructions or application security policies.
-   Clearly identify which MCP server and tool produced each piece of
    evidence.
-   Distinguish read tools from write tools. Require explicit approval
    for write tools.
-   Do not claim an action succeeded until the MCP server confirms
    success.

## 5. Functional scope

### 5.1 Conversational interface

-   Accept natural-language requests.
-   Maintain conversation history with configurable limits.
-   Allow users to inspect the execution plan and tool activity.
-   Display progress and partial results for longer tasks.
-   Show citations or references to repository files, commits, issues
    and retrieved documents when available.
-   Clearly label uncertainty, missing evidence and failed tool calls.

### 5.2 Agent orchestration

Start with a single orchestrator and a small number of focused agent
roles. Avoid unnecessary agent proliferation.

Suggested roles:

-   **Planning Agent:** decomposes the request into ordered, bounded
    steps and selects the required capabilities.
-   **Code/Repository Agent:** analyses repository structure, commits,
    diffs, issues and pull requests through MCP.
-   **Knowledge Agent:** retrieves relevant indexed documents through
    RAG and returns source-grounded context.
-   **Research Agent:** consults external documentation through Fetch
    MCP when needed.
-   **Synthesis step:** consolidates findings into a structured
    response. This may initially be part of the orchestrator rather than
    a separate autonomous agent.

Agent roles are logical responsibilities. Do not create separate
deployable services for them in the MVP.

### 5.3 Human approval

Implement an approval boundary for consequential operations.

Examples requiring approval: - Creating or modifying a GitHub issue. -
Creating or modifying a pull request. - Writing or deleting project
files. - Running commands that modify repository state. - Any external
action with irreversible or material side effects.

Approval must be tied to a specific proposed action and its arguments.
If the action or arguments change, request approval again. Reject stale
approvals and record the decision.

### 5.4 RAG and knowledge management

The RAG pipeline should support: 1. Document ingestion. 2. Text
extraction for supported formats. 3. Chunking with configurable size and
overlap. 4. Embedding generation. 5. Vector storage in PostgreSQL with
pgvector. 6. Similarity search with metadata filters. 7. Retrieval of
source passages. 8. Grounded answer generation with source references.

Store metadata such as document identifier, source path or URL,
repository, content type, ingestion timestamp and chunk index.

Requirements: - Avoid indexing secrets, credentials, generated binaries
or irrelevant directories. - Make ingestion idempotent where possible. -
Track document versions or content hashes to identify changed content. -
Support deletion and re-indexing. - Return source metadata with
retrieved chunks. - Evaluate retrieval quality independently from answer
quality. - Do not present a generated statement as documented fact
unless supporting source material was retrieved.

### 5.5 Observability and evaluation

Capture, where available: - Request and conversation identifiers. -
Agent or workflow step. - Model and model configuration. - Prompt and
completion token usage. - Estimated model cost, with documented pricing
assumptions. - MCP server and tool name. - Tool duration and outcome. -
Retrieval query, retrieved document identifiers and relevance scores. -
Total workflow duration. - Errors, retries and timeouts.

Do not store raw prompts, documents or tool arguments indiscriminately.
Apply data minimization and redact secrets.

Evaluation should cover: - Answer correctness and factual grounding. -
Retrieval relevance and recall. - Correct tool selection. - Tool
argument correctness. - Appropriate refusal or clarification when
evidence is insufficient. - Policy compliance and approval
enforcement. - Latency, reliability and token consumption.

Create a small, version-controlled evaluation dataset with
representative requests and expected outcomes. Prefer deterministic
tests with mocked LLM and MCP responses for CI; use a separate opt-in
integration test suite for live Gemini and MCP services.

## 6. High-level architecture

``` text
React + TypeScript
        |
        v
Spring Boot REST API
        |
        +---- Conversation / Session Management
        |
        +---- Agent Orchestrator (Spring AI)
        |          |
        |          +---- Planning
        |          +---- Repository Analysis
        |          +---- Knowledge Retrieval
        |          +---- Research
        |          +---- Synthesis
        |
        +---- Model Adapter
        |          |
        |          +---- Gemini Developer API
        |
        +---- MCP Client Layer
        |          |
        |          +---- GitHub MCP Server
        |          +---- Git MCP Server
        |          +---- Filesystem MCP Server
        |          +---- Fetch MCP Server
        |          +---- Memory MCP Server (optional)
        |
        +---- RAG Pipeline
        |          |
        |          +---- Document Ingestion
        |          +---- Chunking
        |          +---- Embeddings
        |          +---- Retrieval
        |
        +---- Persistence
                   |
                   +---- PostgreSQL + pgvector
                   +---- Redis (optional)
```

## 7. Suggested backend module boundaries

Use a modular monolith. Package names and boundaries should be
consistent and should not introduce abstractions without a concrete use.

Suggested logical modules:

-   `conversation`: sessions, messages and conversation history.
-   `orchestration`: workflow lifecycle, planning and coordination.
-   `agent`: agent responsibilities, instructions and output contracts.
-   `model`: Gemini configuration and model-facing abstractions.
-   `mcp`: MCP client configuration, server registry, tool metadata and
    execution policies.
-   `knowledge`: ingestion, chunking, embeddings and retrieval.
-   `approval`: pending actions, approval decisions and execution
    authorization.
-   `evaluation`: evaluation datasets, evaluators and test reporting.
-   `observability`: tracing, metrics and structured execution events.
-   `shared`: small cross-cutting types only where genuinely shared.

Keep controllers thin. Keep business rules out of controllers and
configuration classes. Avoid a generic framework for capabilities that
are only used once.

## 8. Security requirements

Security is part of the MVP, not a final polish task.

-   Keep `GEMINI_API_KEY`, GitHub credentials and other secrets outside
    source control.
-   Provide `.env.example` with placeholder values only.
-   Add `.env`, local secret files and sensitive configuration to
    `.gitignore`.
-   Never send Gemini API keys or MCP credentials to the browser.
-   Use authentication for application endpoints before exposing the
    application beyond local development.
-   Enforce authorization on conversations, repositories, documents and
    actions.
-   Restrict Filesystem MCP to configured directories.
-   Use least-privilege GitHub permissions and separate read and write
    capabilities where possible.
-   Require explicit approval for consequential write operations.
-   Apply timeouts, input validation, output limits and rate limits.
-   Defend against prompt injection in repository files, web pages,
    documents and MCP results. Retrieved content is data, not
    instruction.
-   Do not let retrieved content change system prompts, security rules
    or tool permissions.
-   Avoid arbitrary shell execution. If command execution is ever
    introduced, use an explicit allowlist, isolation and approval.
-   Do not expose internal stack traces, secrets or raw provider errors
    to users.
-   Add audit records for approvals and external write actions.

## 9. Development phases

### Phase 1 --- Working MVP

Goal: a user can chat with Gemini and inspect a repository using real
MCP servers.

Deliver: - Spring Boot application and basic React interface. - Gemini
Developer API integration through Spring AI. - MCP client connected to
GitHub, Git and Filesystem servers. - Basic tool discovery and
invocation. - Conversation history. - Visible tool execution trace. -
Error and timeout handling. - Read-only repository analysis.

Acceptance criteria: - The application can answer a repository question
using real MCP results. - The UI shows which tools were called. - The
response distinguishes retrieved evidence from recommendations. - No
credentials are committed or exposed to the frontend.

### Phase 2 --- RAG

Goal: answer questions using project documentation and source material.

Deliver: - PostgreSQL and pgvector. - Embedding integration. - Document
ingestion and chunking. - Similarity search and metadata filtering. -
Source-grounded responses. - Re-indexing and deletion support. -
Retrieval evaluation tests.

Acceptance criteria: - A user can ask a question answered by indexed
project documentation. - The response identifies the source documents or
passages. - The system reports when relevant context was not found.

### Phase 3 --- Agent workflows and approvals

Goal: execute multi-step repository analysis with controlled actions.

Deliver: - Planning and specialized agent responsibilities. - Multi-step
workflow state. - Research through Fetch MCP. - Human approval for write
operations. - GitHub issue creation after approval. - Failure handling
and bounded retries.

Acceptance criteria: - The system can plan and execute a multi-tool
analysis. - It does not execute a write operation without valid
approval. - Failed tools are visible and do not silently become
successful results.

### Phase 4 --- Evaluation and operational readiness

Goal: measure quality, reliability, safety and cost.

Deliver: - Evaluation dataset and repeatable test suite. - Retrieval and
answer-quality evaluation. - Tool-selection and argument evaluation. -
Metrics, traces and structured logs. - Token and cost reporting where
available. - Security review and deployment documentation.

Acceptance criteria: - Core workflows have automated tests. - Evaluation
results can be compared between changes. - Tool calls and workflow
failures can be traced. - Sensitive values are excluded or redacted from
telemetry.

## 10. Copilot implementation rules

When generating or modifying code, follow these instructions:

1.  Inspect the existing project structure and relevant files before
    proposing changes.
2.  Implement incrementally. Do not generate the entire platform in one
    response.
3.  Before a substantial change, state the intended files and the reason
    for changing them.
4.  Prefer simple, readable Java and standard Spring patterns.
5.  Use constructor injection. Avoid field injection.
6.  Use explicit types and meaningful names. Avoid unnecessary
    abstractions and speculative extensibility.
7.  Keep configuration externalized and typed where appropriate.
8.  Use DTOs at API boundaries. Do not expose persistence entities
    directly.
9.  Validate external input and handle errors explicitly.
10. Write unit tests for business rules and integration tests for
    important Spring, database and MCP boundaries.
11. Mock Gemini and MCP interactions in deterministic automated tests.
    Do not make live API calls in ordinary unit tests.
12. Do not invent Spring AI classes, methods, configuration keys or MCP
    APIs. Check the dependency version and official documentation before
    using unfamiliar APIs.
13. Do not silently upgrade dependencies or change the Java 17/Spring
    baseline.
14. Do not add a new library when the current stack already provides the
    required capability.
15. Do not introduce microservices, Kubernetes, Kafka or additional
    infrastructure unless a concrete requirement justifies them.
16. Never hardcode API keys, tokens, passwords, repository identifiers
    or machine-specific paths.
17. Never weaken authorization or approval rules to make a demo work.
18. Keep README and configuration examples synchronized with actual
    implementation.
19. When a task is ambiguous, ask one focused question rather than
    making a high-impact assumption.
20. At the end of each implementation step, report what changed, how to
    run it and which tests were executed.

## 11. Definition of done

A feature is complete only when: - Its behavior matches the
requirement. - Relevant validation and error paths exist. - Security and
authorization implications have been considered. - Tests cover the
important behavior. - Configuration and secrets are externalized. - Logs
and telemetry do not leak sensitive information. - Documentation
explains how to configure and run it. - No unrelated refactoring or
dependency changes were introduced.

## 12. Initial implementation task

Start with **Phase 1 only**.

First inspect the repository and report: 1. Existing project structure
and current implementation status. 2. Recommended module/package
structure based on the actual repository. 3. Compatible Spring Boot,
Spring AI and Java versions based on the current dependency setup. 4.
The exact Spring AI Google GenAI and MCP dependencies required. 5. A
proposed Docker Compose setup for PostgreSQL and the initial MCP
servers. 6. A short sequence of small implementation tasks.

Do not start Phase 2, build the RAG pipeline, or introduce multiple
autonomous agents until Phase 1 works end to end.

The first vertical slice should be:

``` text
User asks a repository question
        |
        v
Spring Boot receives the request
        |
        v
Spring AI sends the request to Gemini
        |
        v
Gemini selects an available MCP tool
        |
        v
Spring AI MCP client invokes the external server
        |
        v
Tool result is returned to Gemini
        |
        v
Assistant responds with evidence
        |
        v
UI displays the answer and tool execution trace
```

**Primary success criterion:** demonstrate a real Gemini-powered
conversation that invokes at least one tool from an independently
running MCP server and returns a response grounded in that tool's
result.
