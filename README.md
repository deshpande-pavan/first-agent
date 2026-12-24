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
- **Spring Boot 3.x**
- **Spring AI**
- **Ollama**
- **SystemOne**
- **MySQL** (for Session Persistence)
- **Lombok**

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 25
- Maven 3.8+
- Access to an Ollama instance or SystemOne credentials
- A running MySQL database (optional, for session storage)

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd first-agent
   ```

2. Build the project:
   ```bash
   ./mvnw clean install
   ```

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

## Configuration

Configure your AI model providers in `src/main/resources/application.yaml`.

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

Perform a simple, stateless query to the AI.

**Example Request:**
`curl "http://localhost:8080/query?query=What is the capital of France?"`

### Chat Endpoint

`GET /chat?query={query}&conversationId={conversationId}`

Perform a conversational chat that maintains memory based on the provided `conversationId`.

**Example Request:**
`curl "http://localhost:8080/chat?query=Who is the president of France?&conversationId=123"`

### Weather API Endpoint

`GET /weather?query={query}`

Get the current weather information using a query. This endpoint uses tools to retrieve weather data based on the
location or question provided in the query.

**Example Request:**
`curl "http://localhost:8080/weather?query=What is the weather like in New York?"`

## License

This project is currently under a custom license. See the `LICENSE` file for details.
