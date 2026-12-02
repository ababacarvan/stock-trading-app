# 📈 Stock Trading App — AI-Powered Stock Trading Platform

**An intelligent stock trading platform built with Spring Boot 4, Spring AI, Python LangChain, and Model Context Protocol (MCP).**


---

## 📌 Overview

**Stock Trading App** is a simulated stock trading platform designed using a modern, distributed microservices architecture.

The platform allows users to manage their investment portfolios, execute BUY/SELL orders, monitor stock prices in real time, and interact with intelligent AI agents capable of performing actual platform operations through the **Model Context Protocol (MCP)**.

The project combines two AI ecosystems:

- **Java ecosystem:** Spring Boot 4, Spring AI, and MCP.
- **Python ecosystem:** FastAPI, LangChain, LangGraph, and LangChain MCP Adapters.

Both AI implementations communicate with the same microservices through MCP, demonstrating interoperability between Java and Python using a standardized tool integration protocol.

### 🎯 Main Objectives

- Build a scalable stock trading platform using microservices.
- Implement secure authentication using JWT.
- Manage user wallets and investment portfolios.
- Simulate real-time stock market price fluctuations.
- Process trading operations using synchronous and asynchronous communication.
- Integrate AI agents capable of understanding natural-language requests.
- Expose business operations through MCP tools.
- Stream market data through WebSockets.

---

## 🏗️ System Architecture

The application consists of seven main microservices and supporting infrastructure.

### Architecture Diagram

```mermaid
flowchart TB
    U[Users / Frontend]

    U --> GW[API Gateway :8088]

    GW --> US[User Service :8081]
    GW --> OS[Order Service :8082]
    GW --> MS[Market Data Service :8083]
    GW --> PS[Portfolio Service :8084]

    GW --> AIJ[AI Agentic :8089]
    GW --> AIP[Python AI Service :8085]

    E[Eureka Server] -. Service Discovery .-> GW
    E -.-> US
    E -.-> OS
    E -.-> MS
    E -.-> PS

    AIJ --> MCP[Model Context Protocol]
    AIP --> MCP

    MCP --> US
    MCP --> OS
    MCP --> MS
    MCP --> PS

    OS -->|OpenFeign| US
    OS -->|OpenFeign| MS
    PS -->|OpenFeign| MS

    US --> K[Apache Kafka]
    OS --> K
    MS --> K

    MS --> R[(Redis)]
    MS --> WS[WebSocket STOMP]

    K --> PS
    K --> CON[Event Consumers]

    US --> DB1[(H2)]
    OS --> DB2[(H2)]
    MS --> DB3[(H2)]
    PS --> DB4[(H2)]

    AIJ --> GROQ[Groq LLM]
    AIP --> GROQ
```

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21, Python 3.11+ |
| Backend Framework | Spring Boot 4.2 |
| AI Framework (Java) | Spring AI 2.1 |
| AI Framework (Python) | LangChain, LangGraph |
| LLM Provider | Groq API |
| AI Model | GPT-OSS 120B |
| AI Integration | Model Context Protocol (MCP) |
| Python API | FastAPI |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Inter-service Communication | OpenFeign |
| Messaging | Apache Kafka |
| Caching | Redis |
| Database | H2, extensible to PostgreSQL |
| Authentication | Spring Security, JWT |
| Password Encryption | BCrypt |
| Real-time Communication | WebSocket, STOMP |
| Java Build Tool | Maven |
| Python Server | Uvicorn |
| Validation | Jakarta Validation, Pydantic |

---

## 🧩 Microservices

### 1. User Service — Port 8081

Responsible for user management, authentication, and wallet operations.

**Features:**

- User registration and authentication.
- JWT access token and refresh token generation.
- Automatic wallet creation with an initial balance of €10,000.
- Wallet management.
- Deposit operations (`addFunds`).
- Withdrawal operations (`deductFunds`).
- Wallet credit operations (`creditFunds`).
- Publication of Kafka event `user.registered`.
- MCP tools for AI agent integration.

### 2. Order Service — Port 8082

Responsible for stock trading operations.

**Features:**

- BUY and SELL order execution.
- Balance validation before order execution.
- Stock price verification.
- Integration with User Service through OpenFeign.
- Integration with Market Data Service.
- Kafka events:
   - `order.executed`
   - `order.failed`
- MCP tool: `placeOrder`.

### 3. Market Data Service — Port 8083

Responsible for stock market simulation and real-time price distribution.

**Features:**

- Stock price simulation.
- Automatic price updates every 2 seconds.
- Random price variation of approximately ±0.5%.
- Redis caching for low-latency price retrieval.
- Real-time WebSocket communication.
- STOMP topic: `/topic/prices/{symbol}`.
- Kafka event: `stock.price.updated`.
- MCP tools:
   - `getCurrentPrice`
   - `getAllPrices`.

### 4. Portfolio Service — Port 8084

Responsible for portfolio aggregation and investment performance calculation.

**Features:**

- Retrieve user investment portfolios.
- Aggregate stock holdings.
- Calculate total invested capital.
- Calculate current portfolio valuation.
- Calculate profit and loss (P&L).
- Calculate individual stock performance.
- Calculate overall portfolio performance.
- Integration with Market Data Service.
- MCP tool: `getPortfolio`.

### 5. API Gateway — Port 8088

Provides a centralized entry point for all application services.

**Features:**

- Centralized request routing.
- JWT token validation.
- Reactive GlobalFilter implementation.
- Dynamic service discovery through Eureka.
- User identity propagation using `X-User-Id`.
- Removal of client-provided identity headers.
- Public endpoint whitelist.

**Public endpoints:**

- `/login`
- `/register`
- `/ws`
- `/actuator/health`

### 6. AI Agentic — Port 8089

Java-based AI agent implemented with Spring AI.

**Features:**

- Spring AI ChatClient integration.
- Groq LLM integration.
- MCP Client using Streamable HTTP.
- Connections to all four MCP servers.
- Automatic MCP tool discovery.
- Natural-language interaction with trading services.
- REST endpoint: `/ai/chat?query=...`.

### 7. AI Service — Python — Port 8085

An alternative AI agent implementation using Python and LangChain.

**Technologies:**

- FastAPI
- LangChain
- LangGraph
- Pydantic
- LangChain MCP Adapters
- Groq
- Uvicorn
- python-dotenv

**Features:**

- Multi-server MCP integration.
- `MultiServerMCPClient` for connecting to multiple MCP servers.
- Dynamic MCP tool discovery.
- Tool-calling agent.
- Multi-step reasoning and execution.
- Natural-language processing.
- REST endpoint: `POST /ai/chat`.

---

## 🔄 Inter-Service Communication

The platform uses three communication mechanisms.

### 1. Synchronous Communication — OpenFeign

OpenFeign enables direct communication between microservices.

```text
Order Service
    |
    | OpenFeign
    |
    +----> User Service
    |       Wallet debit / credit
    |
    +----> Market Data Service
            Current stock prices

Portfolio Service
    |
    | OpenFeign
    |
    +----> Market Data Service
            Stock valuation
```

### 2. Asynchronous Communication — Apache Kafka

Kafka handles event-driven communication between microservices.

| Kafka Topic | Producer | Purpose |
|---|---|---|
| `user.registered` | User Service | User registration events |
| `order.executed` | Order Service | Successfully executed orders |
| `order.failed` | Order Service | Failed trading operations |
| `stock.price.updated` | Market Data Service | Stock price updates |

**Benefits:**

- Loose coupling between services.
- Asynchronous event processing.
- Improved scalability.
- Event-driven architecture.
- Easier integration of additional consumers.

### 3. Real-Time Communication — WebSocket

Market Data Service distributes stock prices using WebSocket and STOMP.

```text
Market Data Service
        |
        | WebSocket / STOMP
        |
        v
/topic/prices/{symbol}
        |
        v
Frontend Clients
```

Clients can subscribe to stock symbols and receive price updates without continuously polling the REST API.

---

## 🤖 Artificial Intelligence & MCP Integration

One of the most important features of this project is the integration of AI agents capable of executing business operations.

The platform implements two complementary AI agents.

### What is MCP?

**Model Context Protocol (MCP)** is an open protocol that allows AI applications to discover and interact with external tools and services.

Instead of implementing separate integrations for every business operation, the AI agent connects to MCP servers and dynamically discovers the tools they expose.

### AI Architecture

```mermaid
flowchart TD
    U[User Natural Language Request]

    U --> A{AI Agent}

    A --> JAVA[Spring AI Agent]
    A --> PY[Python LangChain Agent]

    JAVA --> LLM[Groq GPT-OSS-120B]
    PY --> LLM

    LLM --> MCP[MCP Client]

    MCP --> US[User MCP Server]
    MCP --> OS[Order MCP Server]
    MCP --> MS[Market MCP Server]
    MCP --> PS[Portfolio MCP Server]

    US --> DB[(Business Data)]
    OS --> DB
    MS --> DB
    PS --> DB

    MCP --> R[AI Response]
```

### Example AI Trading Scenario

A user can interact with the AI assistant using a natural-language request:

**User:**

```text
What is the current price of AAPL?
Buy 10 shares if my wallet balance is sufficient.
```

**AI Agent Execution Workflow:**

1. Understand the user's request.
2. Retrieve the current AAPL stock price using `getCurrentPrice`.
3. Retrieve the user's wallet information using `getUserById`.
4. Calculate the total purchase cost.
5. Verify whether the wallet has sufficient funds.
6. Call `placeOrder` with the appropriate parameters if the operation is authorized and affordable.
7. Return an execution summary to the user.

**Example response:**

```text
Trading request processed.

Symbol: AAPL
Order Type: BUY
Quantity: 10
Execution Price: 185.50 EUR
Total Amount: 1,855.00 EUR
Status: EXECUTED
```

*Illustrative response using simulated market data.*

### Why Two AI Implementations?

The project provides two implementations of the same AI integration concept.

| Criteria | Spring AI Agent | Python AI Service |
|---|---|---|
| Language | Java 21 | Python 3.11+ |
| Framework | Spring AI 2.1 | LangChain |
| API | Spring Boot REST | FastAPI |
| MCP Integration | Spring AI MCP Client | LangChain MCP Adapters |
| LLM | Groq | Groq |
| Main Advantage | Native Spring ecosystem integration | Flexible AI orchestration |
| Main Use Case | Enterprise Java integration | Advanced AI experimentation |

This dual implementation demonstrates interoperability between the Java and Python ecosystems through a shared MCP-based architecture.

---

## 🔐 Security

Security is implemented primarily through JWT authentication and centralized API Gateway validation.

### Authentication

- JWT-based authentication.
- HS256 token signing.
- Access tokens with a 15-minute lifetime.
- Refresh tokens with a 7-day lifetime.
- BCrypt password hashing.

### API Gateway Security

- Centralized JWT validation.
- Reactive request filtering.
- Explicit public endpoint whitelist.
- Injection of the authenticated user identity through `X-User-Id`.
- Removal of client-supplied identity headers to prevent header spoofing.

### Environment Security

Sensitive configuration is managed through environment variables.

```env
GROQ_API_KEY=your_groq_api_key
BASE_URL_AI=https://api.groq.com/openai/v1
JWT_SECRET=your_secure_jwt_secret
```

Never commit API keys, JWT secrets, or other sensitive credentials to version control.

---

## 🚀 Getting Started

### Prerequisites

Before running the application, make sure you have installed:

| Tool | Version |
|---|---|
| Java | 21 |
| Maven | 3.9+ |
| Python | 3.11+ |
| Docker | Latest stable |
| Docker Compose | Latest stable |
| Git | Latest stable |
| Groq API Key | Required |

### 1. Clone the Repository

```bash
git clone https://github.com/ababacarvan/stock-trading-app.git

cd stock-trading-app
```

### 2. Start Infrastructure Services

Start Kafka and Redis using Docker Compose.

```bash
docker-compose up -d
```

Check running containers:

```bash
docker-compose ps
```

Make sure Kafka and Redis are ready before starting dependent services.

### 3. Start Spring Boot Microservices

Start the services in the following order:

**Step 1 — Eureka Server**

```bash
mvn spring-boot:run -pl eureka-server
```

**Step 2 — User Service**

```bash
mvn spring-boot:run -pl user-service
```

**Step 3 — Market Data Service**

```bash
mvn spring-boot:run -pl market-data-service
```

**Step 4 — Order Service**

```bash
mvn spring-boot:run -pl order-service
```

**Step 5 — Portfolio Service**

```bash
mvn spring-boot:run -pl portfolio-service
```

**Step 6 — API Gateway**

```bash
mvn spring-boot:run -pl api-gateway
```

**Step 7 — Spring AI Agent**

```bash
mvn spring-boot:run -pl ai-agentic
```

### 4. Start Python AI Service

Navigate to the Python service directory:

```bash
cd ai-service
```

Create a virtual environment:

```bash
python -m venv venv
```

Activate the environment.

**Linux / macOS:**

```bash
source venv/bin/activate
```

**Windows:**

```powershell
.\venv\Scripts\Activate.ps1
```

Install dependencies:

```bash
pip install -r requirements.txt
```

Create a `.env` file:

```env
GROQ_API_KEY=your_groq_api_key
BASE_URL_AI=https://api.groq.com/openai/v1
```

Start the FastAPI application:

```bash
uvicorn app.main:app --reload --host 0.0.0.0 --port 8085
```

The Python AI service will be available at:

```text
http://localhost:8085
```

### 5. Verify the Services

Check the following endpoints, provided that the corresponding routes are configured:

| Service | URL |
|---|---|
| Eureka Dashboard | `http://localhost:8761` |
| User Service | `http://localhost:8081` |
| Order Service | `http://localhost:8082` |
| Market Data Service | `http://localhost:8083` |
| Portfolio Service | `http://localhost:8084` |
| Python AI Service | `http://localhost:8085` |
| API Gateway | `http://localhost:8088` |
| Spring AI Agent | `http://localhost:8089` |

---

## 📡 API Endpoints

### User Service

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users/register` | Register a new user |
| POST | `/api/users/login` | Authenticate a user |
| GET | `/api/users/{id}` | Retrieve user information |
| POST | `/api/users/refresh-token` | Refresh authentication token |

### Order Service

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Place a trading order |
| GET | `/api/orders/{id}` | Retrieve an order |
| GET | `/api/orders/user/{userId}` | Retrieve user orders |

### Market Data Service

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/market/prices` | Retrieve all stock prices |
| GET | `/api/market/prices/{symbol}` | Retrieve a stock price |

### Portfolio Service

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/portfolios/{userId}` | Retrieve user portfolio |

*These endpoints are representative documentation paths. Adjust them to match the actual controller mappings in your repository.*

### Spring AI Agent

```http
GET /ai/chat?query=What%20is%20the%20current%20price%20of%20AAPL
```

### Python AI Service

```http
POST /ai/chat
Content-Type: application/json
```

Example request:

```json
{
  "query": "Show me the current price of AAPL",
  "userId": "user-id"
}
```

*The request fields should match the actual FastAPI Pydantic request model.*

---

## 🧪 Testing

The platform can be tested using the following tools:

- **Postman:** REST API testing.
- **Swagger / OpenAPI:** API documentation, if configured.
- **JUnit 5:** Java unit testing.
- **Mockito:** Mocking dependencies.
- **Spring Boot Test:** Integration testing.
- **FastAPI Swagger UI:** Python API testing.
- **Kafka UI:** Event monitoring, if installed.
- **Redis CLI:** Cache inspection.

FastAPI documentation:

```text
http://localhost:8085/docs
```

---

## 📁 Project Structure

```text
stock-trading-app/
│
├── eureka-server/
│
├── user-service/
│
├── order-service/
│
├── market-data-service/
│
├── portfolio-service/
│
├── api-gateway/
│
├── ai-agentic/
│   └── src/
│       └── main/
│           ├── java/
│           └── resources/
│
├── ai-service/
│   ├── app/
│   │   ├── main.py
│   │   ├── agents/
│   │   ├── config/
│   │   └── models/
│   ├── requirements.txt
│   └── .env.example
│
├── docker-compose.yml
├── pom.xml
├── .gitignore
└── README.md
```

*Illustrative structure based on the described architecture.*

---

## 🔮 Future Improvements

Potential enhancements for future versions:

- React / Next.js trading dashboard.
- Advanced candlestick charts.
- Historical market data and analytics.
- Portfolio performance visualization.
- AI-powered investment recommendations.
- Automated trading strategies.
- Stop-loss and take-profit orders.
- Real stock market API integration.
- PostgreSQL production persistence.
- Kubernetes deployment.
- Docker-based microservices orchestration.
- Distributed tracing with Micrometer and Zipkin.
- Prometheus and Grafana monitoring.
- Comprehensive integration and end-to-end tests.
- Improved financial transaction consistency and auditability.

---

## 💡 Technical Skills Demonstrated

This project demonstrates practical experience with:

- Microservices Architecture.
- Java 21 and Spring Boot 4.
- Spring Cloud and Netflix Eureka.
- Reactive API Gateway.
- Spring AI and LLM Integration.
- Model Context Protocol (MCP).
- Python and FastAPI.
- LangChain and LangGraph.
- AI Agents and Tool Calling.
- Apache Kafka and Event-Driven Architecture.
- Redis and Distributed Caching.
- OpenFeign and Service-to-Service Communication.
- JWT Authentication and Spring Security.
- WebSocket and STOMP.
- Java / Python Interoperability.
- REST API Design.
- Docker and Microservices Deployment.

---

## 👨‍💻 Author

**Ababacar GADIAGA**

Full Stack Developer | Java & Spring Boot | React & Next.js

- **GitHub:** [github.com/ababacarvan](https://github.com/ababacarvan/)
- **LinkedIn:** [Ababacar GADIAGA](https://www.linkedin.com/in/ababacar-gadiaga-b06781222/)

---

---

⭐ **If you find this project interesting, don't forget to star the repository!**

*Built with Java, Python, Spring AI, LangChain, and MCP.*