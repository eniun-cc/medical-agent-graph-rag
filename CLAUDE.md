# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

A medical knowledge graph Q&A system using Agent + Graph RAG architecture. Users query diseases, symptoms, drugs, foods, and medical checks in natural language. The system retrieves structured evidence from a Neo4j knowledge graph and falls back to the DeepSeek LLM when graph queries don't match.

**Stack:** Java 17 / Spring Boot 3.2.5 (backend), Vue 3 + Vite 4 + Element Plus (frontend), Python 3.9+ (data import), Neo4j 5.26.26 (graph database).

This is **not** a git repository (no `.git/` directory, no `.gitignore`).

## Common commands

### Backend (Java / Maven)

All commands run from `backend-java/`.

```bash
# Run the backend (development)
mvn spring-boot:run
# ...or use the wrapper scripts:
run_mvn.bat spring-boot:run

# Compile only (no tests)
mvn clean compile
# ...or:
compile_check.bat

# Package JAR (skip tests, no test files exist)
mvn clean package -DskipTests
# Produces: target/medical-kg-rag-1.0.0.jar
```

The embedded Maven is at `tools/maven/apache-maven-3.9.9/`. The wrapper scripts reference it directly.

### Frontend (Vue 3 / Vite)

All commands run from `frontend-vue/`.

```bash
npm run dev       # Vite dev server on port 5173, proxies /api → localhost:8080
npm run build     # Production build to dist/
npm run preview   # Preview production build
```

### Python data import

```bash
cd kg-python/
pip install neo4j tqdm
python build_medicalgraph.py
# Reads data/medical.json, writes nodes/relationships to Neo4j, exports dict/ text files.
```

### Neo4j

```bash
# Start Neo4j (windows):
scripts/start-neo4j.bat
scripts/start-neo4j-simple.bat

# Reset password:
scripts/reset-neo4j-password.bat
```

Neo4j listens on Bolt `localhost:7687` and HTTP `localhost:7474`. Credentials: user `neo4j`, password `123456` (configured in `application.yml`). The pre-built database files are in `neo4j-data/data/`.

## Architecture

### Request flow (the core pipeline)

```
User question
  → AhoCorasickUtil (AC automaton, dictionary-based entity extraction from classpath:dict/)
  → QuestionClassifier (keyword-based classification into 18 question types + "others")
  → CypherBuilder (converts question type + entities → Cypher query)
  → MedicalGraphService.queryGraph() (executes Cypher against Neo4j via Neo4jRepository)
  → AnswerTemplate (fills Chinese answer template with graph results)
  → Fallback: if graph returns empty, calls DeepSeekService (DeepSeek LLM API)
  → ChatResponse returned to ChatController
```

### Key backend packages (`com.medical.kg`)

| Package | Role |
|---|---|
| `controller/` | `ChatController` — REST endpoints `POST /api/kg/chat`, `GET /api/kg/health` |
| `service/` | `IntentService` (facade), `MedicalGraphService` (orchestrator), `QuestionClassifier`, `DeepSeekService` |
| `repository/` | `DiseaseRepository` (Spring Data Neo4j with `@Query`), `Neo4jRepository` (raw Cypher via driver) |
| `domain/entity/` | `@Node` entities: Disease, Drug, Food, Symptom, Check, Department, Producer |
| `domain/dto/` | `ChatRequest` (question + sessionId), `ChatResponse`, `ApiResponse` |
| `domain/enums/` | QuestionType (18 types), EntityType, RelationType, AgentTool, SafetyLevel |
| `util/` | `AhoCorasickUtil` (loads 7 dict files on startup), `CypherBuilder`, `AnswerTemplate` |
| `agent/tool/` | `AgentTool` (abstract base), 5 tool implementations (DiseaseQA, DrugQA, SymptomQA, FoodQA, CheckQA) — all delegate to `MedicalGraphService.chat()` |
| `config/` | `AppConfig`, `CorsConfig` (allow all origins), `DeepSeekConfig`, `Neo4jConfig` |

### Knowledge graph schema

- **7 node types:** Disease (8,808), Drug (3,828), Food (4,870), Check (3,353), Department (54), Producer (17,201), Symptom (5,998) — total ~44K nodes
- **10 relationship types:** `has_symptom`, `recommand_drug`, `common_drug`, `need_check`, `acompany_with`, `recommand_eat`, `do_eat`, `no_eat`, `drugs_of`, `belongs_to` — total ~291K edges
- **18 question types:** disease symptoms, causes, prevention, treatment, diet, drugs, checks, complications, and more

### Dictionary files

AhoCorasickUtil loads 7 text files from `classpath:dict/` at startup via `@PostConstruct`. These are plain text files with one term per line (disease names, symptoms, drugs, foods, check items, departments, producers). The Python import script generates them from `kg-python/data/medical.json`.

## Important notes

- **No tests exist.** The test directory `backend-java/src/test/` is empty. `pom.xml` includes `spring-boot-starter-test` but it's unused. The frontend has no test scripts either.
- **No TypeScript.** The frontend is plain JavaScript + `.vue` SFCs.
- **Lombok is used heavily** — `@Data`, `@Builder`, `@Slf4j` throughout the Java code. Enable annotation processing in your IDE.
- **Credentials in config files.** `.env` and `application.yml` contain real API keys and passwords. These are not example/template files. Don't commit them if this project is ever placed under version control.
- **Agent tools are thin wrappers.** All 5 tool classes delegate to `MedicalGraphService.chat()`. The `AgentToolEnum` defines 6 names but only 5 are registered, and tool names don't match the enum values. This may be a work-in-progress.
- **CORS is fully open.** `CorsConfig` allows all origins, headers, and methods. This is fine for local development but should be tightened for any deployment.
- **Temperature is set to 0.7** for the DeepSeek LLM calls in `application.yml`, with max 2048 tokens and a 60s read timeout.
