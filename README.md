# First Agent

A Spring Boot application powered by Spring AI to interact with various LLMs and provide intelligent agentic
capabilities.

## Features

- **Conversational Memory**: Maintain context across multiple turns with a unique conversation ID.
- **Multi-Model Support**: Integrated with Ollama and SystemOne.
- **Token Tracking**: Built-in advisors to monitor and log token usage.
- **Session Management**: Efficient memory management with turn-based compaction.
- **Robust Configuration**: Easy-to-configure session properties and model parameters.

## Technologies Used

- **Java 25**
- **Spring Boot 4.x**
- **Spring AI**
- **Ollama**
- **SystemOne**
- **PostgreSQL** (for Session Persistence)
- **Lombok**

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 25
- Maven 3.8+
- Access to an Ollama instance or SystemOne credentials
- A running PostgreSQL database (optional, for session storage), with a `first_agent` database
- The `PG_DB_PASSWORD` environment variable set to the PostgreSQL password

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd first-agent
   ```

2. Create the database and set the PostgreSQL password:
   ```bash
   createdb first_agent
   export PG_DB_PASSWORD="<your-postgres-password>"
   ```

3. Build the project:
   ```bash
   ./mvnw clean install
   ```

4. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

## Configuration

Configure your AI model providers and datasource in `src/main/resources/application.yaml`.

### Database Configuration

Session persistence uses PostgreSQL via JDBC. The password is read from the `PG_DB_PASSWORD` environment variable:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/first_agent
    username: pavandeshpande
    password: ${PG_DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
  ai:
    session:
      repository:
        jdbc:
          initialize-schema: always
```

Set `PG_DB_PASSWORD` before starting the application (for example, in your shell profile) to avoid a missing-placeholder
startup error.

Example Ollama configuration:

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      default-model: gemma4:12b
```

Example SystemOne configuration:

```yaml
spring:
  ai:
    systemone:
      base-url: http://localhost:11434
      decision:
        model: nimble:latest
      api-key: ollama
```

## API Reference

### Query Endpoint

`GET /query?query={query}`

Perform a simple, stateless query to the AI. No conversation context is maintained.

**Request Parameters:**

- `query` (String): The user's question or request.

**Example Request:**

```bash
curl "http://localhost:8080/query?query=What is the capital of France?"
```

**Response Format:**

```json
{
  "content": "The capital of France is Paris.",
  "conversationId": null,
  "timestamp": "2024-01-01T00:00:00Z"
}
```

### Chat Endpoint

`GET /chat?query={query}&conversationId={conversationId}`

Perform a conversational chat that maintains memory based on the provided `conversationId`. The application retains
context across multiple turns.

**Request Parameters:**

- `query` (String): The user's message.
- `conversationId` (String): A unique identifier for the conversation (UUID format).

**Example Request:**

```bash
curl "http://localhost:8080/chat?query=Who is the president of France?&conversationId=123e4567-e89b-12d3-a456-426614174000"
```

**Conversation Flow Example:**

1. First message: "Who is the president of France?"
2. Second message: "What is their political party?"

The AI will remember previous context in conversation 2.

### Weather API Endpoint

`GET /weather?query={query}`

Get the current weather information using a query. This endpoint uses tools to retrieve weather data based on the
location or question provided in the query. The system automatically determines if your query requires weather lookup.

**Request Parameters:**

- `query` (String): The user's weather-related query (e.g., "What is the weather in New York?").

**Example Request:**

```bash
curl "http://localhost:8080/weather?query=What is the weather like in New York?"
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

### RAG API Endpoints

The Retrieval-Augmented Generation (RAG) endpoints enable context-aware question answering by retrieving relevant
information from an indexed vector store.

## POST /api/rag/ingest

Ingest text chunks into the vector store for later retrieval and question answering.

**Request Parameters:**

- `texts` (Array<String>): A list of text chunks to ingest. Each chunk should be a coherent passage of text.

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

**Response Format:**

```json
{
  "textSize": 4,
  "ingestedAt": "2024-01-01T00:00:00Z"
}
```

**Notes:**

- The API accepts text chunks as an array. Each chunk becomes a document in the vector store.
- Documents are indexed for semantic similarity search.
- Ingested documents persist until the application is restarted (unless using external persistence).
- Empty or null arrays will throw an `IllegalArgumentException`.

## GET /api/rag/ask

Ask questions using Retrieval-Augmented Generation. The system retrieves relevant documents from the vector store and
generates an answer based on them.

**Request Parameters:**

- `question` (String): The question to ask. Must be a non-empty string.

**Example Request:**

```bash
curl "http://localhost:8080/api/rag/ask?question=How does the application work?"
```

**Response Format:**

```json
{
  "answer": "The First Agent is a Spring Boot application that uses Spring AI to enable conversational interactions with LLMs. It supports both stateless queries and persistent conversations with memory, along with specialized endpoints like /weather for weather data and /api/rag/ask for retrieval-augmented question answering.",
  "sources": [
    {
      "id": "chunk-id-1",
      "text": "The First Agent is a Spring Boot application powered by Spring AI.",
      "score": 0.95
    }
  ],
  "topK": 4,
  "retrievalTimeMs": 234
}
```

**Request Example:**

```bash
curl "http://localhost:8080/api/rag/ask?question=What is the weather API?"
```

**Notes:**

- The system retrieves up to `topK` (default: 4) relevant documents based on semantic similarity.
- Retrieved documents are concatenated and passed as context to the LLM.
- The answer is generated based on both the retrieved context and your question.
- If no relevant documents are found, the AI will generate a response based on its training data.
- Empty or blank questions will throw an `IllegalArgumentException`.

## RAG Best Practices

1. **Chunk Size**: Break text into meaningful paragraphs (50-200 words each) for better retrieval accuracy.
2. **Context Quality**: Well-structured, clear documents yield better answers.
3. **TopK Tuning**: Adjust the `topK` parameter based on your document count and question complexity.
4. **Index Management**: Regularly update the vector store with new information for up-to-date answers.

## RAG API Endpoints

### Ingest Endpoint

`POST /api/rag/ingest`

Ingest text chunks into the vector store for later retrieval. Accepts a JSON array of strings.

**Example Request:**

```bash
curl -X POST "http://localhost:8080/api/rag/ingest" \
  -H "Content-Type: application/json" \
  -d '["chunk1", "chunk2"]'
```

### Ask Endpoint

`GET /api/rag/ask?question={question}`

Ask a question using Retrieval-Augmented Generation. The system retrieves relevant documents from the vector store and
generates an answer based on them.

**Example Request:**
`curl "http://localhost:8080/api/rag/ask?question=How does the weather API work?"`

## License

This project is currently under a custom license. See the `LICENSE` file for details.
