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
2. Create the `first_agent` database (`createdb first_agent`) and set the `PG_DB_PASSWORD` environment variable to your PostgreSQL password.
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

Session memory is persisted in PostgreSQL via Spring AI's JDBC session repository. Configure the connection in `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/first_agent
    username: pavandeshpande
    password: ${PG_DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
```

`PG_DB_PASSWORD` must be exported in your environment before running the application. The session tables (`ai_session`, `ai_session_event`, `ai_session_index`) are created automatically because `spring.ai.session.repository.jdbc.initialize-schema` is set to `always`.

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

Get weather information using a query-based approach with tool support.

- **Endpoint**: `GET /weather?query={query}`
- **Parameters**:
    - `query` (String): The user's weather query (e.g., "What is the weather in New York?").

## Troubleshooting

Common issues and solutions:

- **Connection Timeout**: Ensure your provider (Ollama, SystemOne) is running and reachable.
- **Memory Issues**: If the conversation history becomes too large, adjust the `compactAfterTurns` setting.
- **Model Not Found**: Verify the model name in your `application.yaml`.

## References

- [Spring AI Documentation](https://docs.spring.io/spring-ai/)
- [Ollama Documentation](https://ollama.com/)
- [SystemOne Documentation](https://docs.spring.io/spring-ai/reference/api/decision/systemone-decision.html)
