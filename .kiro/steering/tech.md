# Technology Stack

## Architecture

Monolithic Spring Boot REST API with layered package organisation. All LLM calls are routed through a LiteLLM proxy (OpenAI-compatible API). Coroutines are used for non-blocking AI calls; the main HTTP layer is Spring MVC (not WebFlux).

## Core Technologies

- **Language**: Kotlin 2.2 (JVM 24)
- **Framework**: Spring Boot 4.0 (spring-boot-starter-webmvc)
- **Build**: Maven (`./mvnw`) — task runner via `just`
- **Database**: PostgreSQL (JPA/Hibernate, DDL auto-update in dev)
- **Async**: Kotlin Coroutines (`kotlinx-coroutines-reactor`) — `suspend` functions on controller methods

## Key Libraries

- **LiteLLM** — local proxy for all LLM/embedding calls; declared as a `@HttpExchange` interface
- **Spring Data JPA** — persistence layer; Hibernate with PostgreSQL dialect
- **Jackson Kotlin module** — JSON serialization/deserialization
- **Docker Compose** (`spring-boot-docker-compose`) — auto-starts Postgres in dev

## Development Standards

### AI Integration Pattern
LLM calls always go through `LiteLLMService` (a Spring declarative HTTP client). Model names are logical aliases (`local-fast`, `local-embed`, `support-assistant`, `writer`) resolved by the LiteLLM proxy. Never call external LLM APIs directly.

### Coroutines
Controllers and services that call LLMs are `suspend` functions. Use `withContext(Dispatchers.IO)` when needed for blocking operations inside coroutines.

### Type Safety
Kotlin compiler flag `-Xjsr305=strict` is active. Use data classes for DTOs; avoid nullable types where not required.

### Testing
JUnit 5 + Kotlin test (`kotlin-test-junit5`). Test classes mirror source packages under `src/test/kotlin/`.

## Development Environment

### Required Tools
- `mise` (version manager), `docker`, `just`, `direnv`, `gitleaks`
- Secret manager: Infisical or 1Password CLI

### Common Commands
```bash
# Dev:   just run         (./mvnw spring-boot:run)
# Build: just build       (./mvnw clean install)
# Test:  just test        (./mvnw test)
# AI:    just ai-start    (start LiteLLM + Langfuse infra)
```

### Required Environment Variables
`LITELLM_MASTER_KEY`, `OPENAI_API_KEY`, `ANTHROPIC_API_KEY`, `LANGFUSE_PUBLIC_KEY`, `LANGFUSE_SECRET_KEY`

## Key Technical Decisions

- **LiteLLM as gateway**: Single proxy for all models — enables model swapping, cost tracking (Langfuse), and local/cloud parity without code changes.
- **Declarative HTTP client**: `@HttpExchange` interface for `LiteLLMService` — keeps AI integration testable and mockable.
- **RAG without a vector DB**: `MiniRagService` embeds markdown knowledge-base files in-memory at startup (cosine similarity). Acceptable for demo scale; replace with a vector store for production.
- **Fine-tuning pipeline**: Load → Clean → Augment → Split → Export (JSONL) → Submit. Runs as a single service orchestrated by `FineTuningPipelineService`.

---
_Document standards and patterns, not every dependency_
