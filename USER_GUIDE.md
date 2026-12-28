# User Guide - First Agent

Welcome to the First Agent documentation. This guide provides detailed information on how to set up, configure, and use
the First Agent application.

## Overview

First Agent is a Spring Boot application powered by Spring AI. It allows users to interact with large language models
(LLMs) in two modes:

1. **Simple Query**: A stateless interaction suitable for quick, one-off questions.
2. **Conversational Chat**: A stateful interaction where the assistant remembers previous messages within a session.

## Installation and Setup

### System Requirements

- **JDK 25**
- **Maven 3.8+**
- **PostgreSQL** (for JDBC session persistence)

### Local Development Setup

1. Clone the repository.
2. Create the `first_agent` database (`createdb first_agent`) and set the `PG_DB_PASSWORD` environment variable to your
   PostgreSQL password.
3. Build the project using `./mvnw clean install`.
4. Configure your environment by editing `src/main/resources/application.yaml`.

## Configuration Guide

The application is highly configurable via `application.yaml`.

### Model Configuration

You can switch between different providers easily.

#### Ollama

Use Ollama for running local models.

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      default-model: gemma4:12b
```

#### SystemOne

Use SystemOne for decision-making and advanced reasoning.

```yaml
spring:
  ai:
    systemone:
      base-url: http://localhost:11434
      decision:
        model: nimble:latest
      api-key: ollama
```

### Database Configuration

Session memory is persisted in PostgreSQL via Spring AI's JDBC session repository. Configure the connection in
`src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/first_agent
    username: pavandeshpande
    password: ${PG_DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
```

`PG_DB_PASSWORD` must be exported in your environment before running the application. The session tables (`ai_session`,
`ai_session_event`, `ai_session_index`) are created automatically because
`spring.ai.session.repository.jdbc.initialize-schema` is set to `always`.

### Session Memory Configuration

The session memory can be configured via `SessionMemoryProperties`.

- `compactAfterTurns`: The number of turns before memory is compacted.
- `keepTurns`: The number of previous turns to retain in the context window.

### Logging and Monitoring

The application includes:

- `SimpleLoggerAdvisor`: Logs the raw input and output of the AI.
- `TokenCountAdvisor`: Tracks and logs the number of tokens used in each request.

## Using the API

### Simple Query

Use this for interactions where no context is needed.

- **Endpoint**: `GET /query`
- **Parameters**:
    - `query` (String): The user's question.

### Conversational Chat

Use this for ongoing conversations where the assistant needs to remember previous turns.

- **Endpoint**: `GET /chat`
- **Parameters**:
    - `query` (String): The user's message.
    - `conversationId` (String): A unique identifier for the conversation.

### Weather API

Get weather information using a query-based approach with tool support. The system automatically detects weather-related
queries and uses the appropriate tools to fetch current weather data.

- **Endpoint**: `GET /weather?query={query}`
- **Parameters**:
    - `query` (String): The user's weather query (e.g., "What is the weather in New York?", "Will it rain today?").

**Example Request:**

```bash
curl "http://localhost:8080/weather?query=What is the weather in New York?"
```

**Response Format:**

```json
{
  "weatherData": {
    "location": "New York",
    "temperature": 72,
    "condition": "Sunny",
    "humidity": 45,
    "timestamp": "2024-01-01T00:00:00Z"
  },
  "conversationId": null,
  "timestamp": "2024-01-01T00:00:00Z"
}
```

### RAG API Guide

The Retrieval-Augmented Generation (RAG) feature enables context-aware question answering. The system stores text chunks
in a vector store and retrieves relevant information to generate accurate answers.

## Overview

The RAG workflow consists of two main operations:

1. **Ingestion**: Add documents/chunks to the vector store for future retrieval.
2. **Query**: Ask questions that leverage the stored knowledge.

This approach improves answer quality by grounding responses in your own context rather than relying solely on general
training data.

## POST /api/rag/ingest

Add text chunks to the vector store for later retrieval and question answering.

**Endpoint**: `POST /api/rag/ingest`

**Request Headers:**

- `Content-Type: application/json`

**Request Body:**

```json
[
  "Chunk 1 of your text content.",
  "Chunk 2 of your text content.",
  "Chunk 3..."
]
```

**Parameters:**

- `texts` (Array<String>): A list of text chunks to ingest. Each chunk represents a coherent passage of information.

**Example Request:**

```bash
curl -X POST "http://localhost:8080/api/rag/ingest" \
  -H "Content-Type: application/json" \
  -d '[
    "The First Agent is a Spring Boot application powered by Spring AI.",
    "It enables intelligent conversational interactions with various LLMs.",
    "The system supports both stateless queries and persistent conversations.",
    "Weather information can be retrieved using the /weather endpoint."
  ]'
```

**Response:**

```json
{
  "textSize": 4,
  "ingestedAt": "2024-01-01T00:00:00Z"
}
```

**Detailed Example with Documentation:**

```bash
curl -X POST "http://localhost:8080/api/rag/ingest" \
  -H "Content-Type: application/json" \
  -d '[
    "Spring AI is a Spring project that enables integration of LLMs (Large Language Models) and other AI technologies.",
    "It provides building blocks like chat clients, prompt templates, and document stores.",
    "The framework simplifies complex AI interactions with standard Java APIs."
  ]'
```

**Error Handling:**

- Returns `400 Bad Request` if the array is null or empty.
- Message: "texts must not be null or empty"

## GET /api/rag/ask

Ask questions using Retrieval-Augmented Generation. The system retrieves relevant documents from the vector store and
generates an answer based on them.

**Endpoint**: `GET /api/rag/ask?question={question}`

**Parameters:**

- `question` (String): The question to ask. Must be a non-empty string.

**Example Request:**

```bash
curl "http://localhost:8080/api/rag/ask?question=What is Spring AI?"
```

**Response Format:**

```json
{
  "answer": "Spring AI is a Spring project that enables integration of LLMs (Large Language Models) and other AI technologies. It provides building blocks like chat clients, prompt templates, and document stores to simplify complex AI interactions with standard Java APIs.",
  "sources": [
    {
      "id": "chunk-doc-1",
      "text": "Spring AI is a Spring project that enables integration of LLMs...",
      "score": 0.9523
    },
    {
      "id": "chunk-doc-2",
      "text": "It provides building blocks like chat clients, prompt templates...",
      "score": 0.8741
    }
  ],
  "topK": 4,
  "retrievalTimeMs": 234,
  "question": "What is Spring AI?"
}
```

**Detailed Request Example:**

```bash
curl "http://localhost:8080/api/rag/ask?question=How do I configure the application for multiple LLM providers?"
```

**Workflow Explanation:**

1. **Retrieval Phase**: The system searches the vector store for documents semantically similar to your question (top K
   matches, default 4).
2. **Context Building**: Retrieved documents are concatenated with separators into a context string.
3. **Generation Phase**: An LLM prompt is constructed: "Context: [documents]\nQuestion: [your question]" and the model
   generates an answer.
4. **Response**: The answer and metadata about retrieval sources are returned.

**Request Error Handling:**

- Returns `400 Bad Request` if the question is null or blank.
- Message: "question must not be null or blank"

## RAG Configuration

### Adjusting TopK Parameter

The default retrieval limit (`topK`) can be adjusted in the `RagService.askQuestion()` method:

```java
// Default behavior
ragService.askQuestion(question); // Uses topK = 4

// Custom topK value
ragService.

askQuestion(question, 8); // Retrieves up to 8 documents
```

**Best Practices:**

- **Small datasets**: Use lower `topK` (2-4) for faster responses.
- **Large datasets**: Use higher `topK` (6-10) for more comprehensive answers.
- **Balanced approach**: Default `topK = 4` works well for most scenarios.

### Document Chunking Guidelines

For optimal RAG performance:

1. **Chunk Size**: Break text into paragraphs of 50-200 words each.
2. **Semantic Coherence**: Each chunk should be a coherent, self-contained passage.
3. **Topic Separation**: Group related concepts together.
4. **No Overlap**: Avoid excessive duplication between chunks.

**Example:**

```json
[
  "The First Agent is a Spring Boot application powered by Spring AI.",
  "It enables intelligent conversational interactions with various LLMs like Ollama and SystemOne.",
  "Built-in advisors help monitor token usage across requests.",
  "Session memory management uses turn-based compaction for efficiency."
]
```

## RAG Best Practices

1. **Pre-populate Index**: Before using the `/ask` endpoint, ingest relevant documents.
2. **Monitor Retrieval Time**: Track how quickly documents are retrieved (logged in `RagService`).
3. **Validate Sources**: Check returned `sources` to understand which information influenced the answer.
4. **Handle Empty Results**: If no relevant documents are found, the AI may generate responses based on training data
   alone.

## RAG Use Cases

- **FAQ Systems**: Ingest your company's FAQ and let users ask questions.
- **Knowledge Bases**: Store technical documentation and enable natural language queries.
- **Meeting Notes**: Ingest meeting transcripts and query for specific topics.
- **Personal Knowledge**: Index your notes and retrieve information conversationally.

## RAG API Guide

The application includes a Retrieval-Augmented Generation (RAG) feature for context-aware question answering.

### Ingest Documents

Ingest text chunks into the vector store:

- **Endpoint**: `POST /api/rag/ingest`
- **Parameters**:
    - `texts` (Array): A list of text chunks to ingest.

**Example Request:**

```bash
curl -X POST "http://localhost:8080/api/rag/ingest" \
  -H "Content-Type: application/json" \
  -d '["First chunk of text", "Second chunk of text"]'
```

### Ask Questions

Ask questions using the RAG system with retrieved context:

- **Endpoint**: `GET /api/rag/ask?question={question}`
- **Parameters**:
    - `question` (String): The question to ask.

**Example Request:**

```bash
curl "http://localhost:8080/api/rag/ask?question=How does the application work?"
```

## Troubleshooting

Common issues and solutions:

- **Connection Timeout**: Ensure your provider (Ollama, SystemOne) is running and reachable.
- **Memory Issues**: If the conversation history becomes too large, adjust the `compactAfterTurns` setting.
- **Model Not Found**: Verify the model name in your `application.yaml`.

## References

- [Spring AI Documentation](https://docs.spring.io/spring-ai/)
- [Ollama Documentation](https://ollama.com/)
- [SystemOne Documentation](https://docs.spring.io/spring-ai/reference/api/decision/systemone-decision.html)
