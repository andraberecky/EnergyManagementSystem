# Energy Management System

A distributed Energy Management System built using a microservices architecture, providing real-time energy consumption monitoring, device management, asynchronous communication, and intelligent customer support.

The platform enables users to manage energy-monitoring devices, track consumption, receive overconsumption alerts, and interact with an AI-powered support chatbot.

## Key Features

- **Microservices Architecture** – Independent services for authentication, user management, device management, monitoring, and customer support.
- **Real-Time Energy Monitoring** – Collects and processes energy consumption measurements from connected devices.
- **Device Management** – Supports device registration, assignment to users, and device monitoring.
- **Asynchronous Communication** – Uses RabbitMQ for message-driven communication between services.
- **Real-Time Notifications** – WebSocket communication with STOMP for instant notifications and customer support messaging.
- **Intelligent Load Balancing** – Implements two load balancing strategies:
  - Rendezvous Hashing
  - Least Backlog
- **Horizontal Scalability** – Uses Docker Swarm to deploy and scale service replicas.
- **AI-Powered Customer Support** – Integrates a rule-based chatbot with Google Gemini API for AI-assisted responses.
- **Authentication and Authorization** – JWT-based authentication and protected application resources.
- **Consumption Statistics** – Stores energy measurements and calculates hourly and daily consumption.

## Architecture

The system consists of multiple independent microservices communicating through synchronous REST APIs and asynchronous RabbitMQ messaging.

```mermaid
flowchart TB
    Client[Frontend - React]
    Gateway[Traefik API Gateway]

    Client --> Gateway

    Gateway --> Auth[Authentication Service]
    Gateway --> User[User Service]
    Gateway --> Device[Device Service]
    Gateway --> Monitoring[Monitoring Service]
    Gateway --> Support[Customer Support Service]

    Simulator[Device Data Simulator] --> LB[Load Balancer Service]
    LB --> Queue[RabbitMQ]
    Queue --> Monitoring

    Auth <--> User
    Device <--> User
    Monitoring <--> Support

    Auth --> DB1[(Auth Database)]
    User --> DB2[(User Database)]
    Device --> DB3[(Device Database)]
    Monitoring --> DB4[(Monitoring Database)]
```

## Microservices

| Service | Responsibilities |
|---|---|
| Authentication Service | User authentication, registration, and JWT generation and validation |
| User Service | User profiles and account management |
| Device Service | Device registration, management, and user assignment |
| Device Data Simulator | Generates simulated energy consumption measurements |
| Load Balancer Service | Discovers monitoring queues and distributes incoming messages |
| Monitoring Service | Processes measurements, stores consumption data, and detects overconsumption |
| Customer Support Service | Chatbot functionality, real-time messaging, and notifications |

## Technology Stack

| Category | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | React, TypeScript, Vite |
| Databases | PostgreSQL |
| Message Broker | RabbitMQ |
| Real-Time Communication | WebSockets, STOMP |
| API Gateway | Traefik |
| Containerization | Docker |
| Orchestration | Docker Swarm |
| Authentication | JWT |
| AI Integration | Google Gemini API |
| Build Tool | Maven |

## Load Balancing Strategies

The Load Balancer Service supports two selectable strategies for distributing incoming device measurements across available Monitoring Service replicas.

### 1. Rendezvous Hashing

Uses a deterministic hashing mechanism to assign device messages to monitoring queues.

- Provides consistent device-to-queue assignment.
- Minimizes reassignment when the number of available replicas changes.
- Maintains predictable message distribution.

### 2. Least Backlog

Selects the monitoring queue with the smallest number of messages waiting to be processed.

- Discovers available queues dynamically.
- Retrieves queue information through the RabbitMQ Management API.
- Distributes incoming messages based on current queue backlog.

The strategy can be selected through the `LOAD_BALANCER_STRATEGY` environment variable.

Supported values:
- `RENDEZVOUS_HASHING`
- `LEAST_BACKLOG`

## Asynchronous Communication

RabbitMQ enables communication between independent services without requiring direct synchronous calls for every operation.

The messaging infrastructure supports:

- Device measurement ingestion.
- User registration and synchronization.
- Device synchronization.
- Monitoring data synchronization.
- Overconsumption notifications.

The system uses message acknowledgments and correlation mechanisms to support reliable message processing.

## Real-Time Communication

The Customer Support Service uses WebSockets and STOMP to provide real-time communication.

The functionality includes:

- Real-time customer support chat.
- Client-to-administrator messaging.
- Instant overconsumption notifications.
- User-specific notification delivery.

## AI-Powered Customer Support

The Customer Support Service combines a rule-based chatbot with Google Gemini API integration.

The chatbot provides automated responses to common user questions, while Gemini integration enables more flexible AI-assisted interactions.

## Database Design

The application uses separate PostgreSQL databases for different services, supporting service independence and data isolation.

The databases store information related to:

- Authentication and credentials.
- User profiles.
- Registered devices and user assignments.
- Energy measurements.
- Hourly consumption statistics.
- Monitored devices.

## Deployment and Scalability

The application is containerized using Docker and deployed through Docker Swarm.

The deployment configuration supports:

- Independent service containers.
- Multiple Monitoring Service replicas.
- Horizontal scaling.
- Service discovery.
- RabbitMQ-based communication.
- Load balancing across monitoring instances.

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- Docker Desktop
- Docker Compose
- Git
- Java and Maven (for local backend development)
- Node.js and npm (for frontend development)

### 1. Clone the repository

```bash
git clone https://github.com/andraberecky/EnergyManagementSystem.git
cd EnergyManagementSystem
```

### 2. Configure environment variables

Create the required `.env` files based on the environment configuration used by the application.

Configure database credentials, RabbitMQ connection settings, JWT secrets, Gemini API credentials, and other required service properties.

**Important:** Never commit real credentials, API keys, or `.env` files to the repository.

### 3. Start the application using Docker Compose

```bash
docker compose up --build
```

### 4. Deploy using Docker Swarm

Initialize Docker Swarm if it has not already been initialized:

```bash
docker swarm init
```

Deploy the application stack:

```bash
docker stack deploy -c docker-stack.yml ems
```

Check the running services:

```bash
docker stack services ems
```

Check service logs:

```bash
docker service logs ems_monitoring-service
```

## Access Points

The default application ports configured for local development and deployment include:

| Component | Port |
|---|---:|
| Frontend | 5173 |
| User Service | 8081 |
| Device Service | 8082 |
| Authentication Service | 8083 |
| Monitoring Service | 8084 |
| Customer Support Service | 8086 |
| Load Balancer Service | 8087 |
| RabbitMQ Management UI | 15672 |
| RabbitMQ | 5672 |
| Traefik Dashboard | 8085 |

Database ports and service routing are defined in the Docker configuration files.

## Project Structure

```text
EnergyManagementSystem/
│
├── Frontend/
├── auth-service/
├── user/
├── device/
├── device-data-simulator/
├── monitoring/
├── load-balancer-service/
├── customer-support/
│
├── traefik/
│   └── dynamic.yml
│
├── docker-compose.yml
├── docker-stack.yml
└── README.md
```

## Project Goals

This project explores the design and implementation of a distributed application, focusing on microservices communication, asynchronous processing, scalability, fault tolerance, and real-time data monitoring.

It demonstrates how multiple independent services can work together to provide a scalable energy management platform.
