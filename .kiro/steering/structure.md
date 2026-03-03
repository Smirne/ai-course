# Project Structure

## Organization Philosophy

**Domain + Layer hybrid**: top-level packages group by capability domain (`support`, `ai`); within each domain, sub-packages follow a layer pattern (`presentation`, `service`, `model`). Root-level `service/` holds core domain logic not yet migrated to a domain package.

## Directory Patterns

### Core Domain Logic
**Location**: `src/main/kotlin/com/ai4dev/tinderfordogs/service/`
**Purpose**: Foundational matching algorithms and core data models (e.g., `DogMatcherService`, `Dog`)
**Example**: `DogMatcherService.kt` — pure business logic, no Spring AI dependencies

### Support Domain
**Location**: `src/main/kotlin/com/ai4dev/tinderfordogs/support/`
**Purpose**: Owner-facing support features — breed compatibility advice (RAG), support chat assistant
**Sub-layers**: `presentation/` (REST controllers), `service/` (business logic), `model/` (DTOs)

### AI Subsystems
**Location**: `src/main/kotlin/com/ai4dev/tinderfordogs/ai/`
**Purpose**: Reusable AI infrastructure shared across domains
**Sub-packages**:
- `common/` — `LiteLLMService` interface + config (`HttpClientConfig`)
- `rag/` — `MiniRagService` (in-memory embedding + cosine retrieval) and `Chunk` model
- `finetuning/` — full fine-tuning pipeline (`presentation/`, `service/`, `model/`)

### Knowledge Base
**Location**: `src/main/resources/knowledge-base/`
**Purpose**: Markdown files used as RAG source documents (loaded at startup by `MiniRagService`)
**Example**: `breed-compatibility.md`, `first-meeting-tips.md`

### Fine-Tuning Data
**Location**: `src/main/resources/fine-tuning/`
**Purpose**: Seed examples (JSON) for the fine-tuning pipeline
**Example**: `seed-examples.json`

### Prompt Templates
**Location**: `prompts/templates/`
**Purpose**: LLM prompt templates used by `just` commands (code review, test generation, commit messages)

### Specs
**Location**: `.kiro/specs/`
**Purpose**: Feature specifications (requirements, design, tasks) following kiro spec-driven development

## Naming Conventions

- **Files**: `PascalCase` for Kotlin classes; `kebab-case` for resources and YAML
- **Controllers**: Suffix `Controller`, placed in `presentation/` package
- **Services**: Suffix `Service`, placed in `service/` package
- **Models/DTOs**: Descriptive names, placed in `model/` package; prefer Kotlin `data class`
- **Tests**: Mirror source path under `src/test/kotlin/`; suffix `Test`

## API Conventions

All REST endpoints follow the pattern `/api/v1/{domain}/{action}`:
- `/api/v1/matches/compatibility` — breed compatibility advice
- `/api/v1/support/ask` — support chat
- `/api/v1/fine-tuning/run` — trigger fine-tuning pipeline

## Code Organization Principles

- Domain services depend on `ai/common/` for LLM access; they do **not** depend on other domains.
- Controllers are thin — delegate all logic to services.
- RAG index is lazily loaded in-memory per controller instance (acceptable for current scale).
- No framework-specific annotations in `service/` classes beyond `@Service`.

---
_Document patterns, not file trees. New files following patterns shouldn't require updates_
