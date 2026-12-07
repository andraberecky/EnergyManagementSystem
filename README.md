# DS2026_30442_Berecky_Andra_Stefana_Assignment_3

# Energy Management System

## 1. Project Description

The Energy Management System (EMS) is a distributed web application designed to manage users, energy consumption devices, and monitor their energy usage.

The application supports two roles:

- **Administrator:** Can manage users, devices, and assign devices to users.
- **Client:** Can view the devices assigned to their account and receive notifications regarding their energy consumption.

The system follows a microservices architecture. Each backend microservice has its own PostgreSQL database, while Traefik acts as a reverse proxy, routing requests and handling authentication validation.

Assignment 3 extends the previous implementation with real-time communication, customer support functionality, and load-balanced device data processing.

The new functionality includes:

- Real-time overconsumption notifications using WebSockets.
- A rule-based customer support system.
- Real-time communication between clients and the administrator.
- A dedicated Load Balancing Service for distributing device measurements across Monitoring Service replicas.
- Docker Swarm deployment and service replication.

## 2. Technologies Used

| Component | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Frontend | React, TypeScript, Vite |
| Database | PostgreSQL |
| Message Broker | RabbitMQ |
| Real-Time Communication | WebSockets |
| Customer Support | Java, Spring Boot, Rule-Based Chatbot |
| Load Balancing | Java, Spring Boot, Rendezvous Hashing, Least Backlog |
| API Documentation | Swagger / OpenAPI |
| Reverse Proxy | Traefik |
| Web Server | Nginx |
| Containerization | Docker |
| Orchestration | Docker Swarm |

## 3. System Architecture

The application consists of the following components:

### 3.1 Authentication Service

- Handles user registration and login.
- Validates user credentials.
- Hashes passwords using BCrypt.
- Generates and validates JWT tokens.
- Provides authentication validation for protected requests.

### 3.2 User Management Service

- Manages user information.
- Provides CRUD operations for users.
- Stores user data in a dedicated PostgreSQL database.
- Communicates with other services when user information needs to be synchronized.

### 3.3 Device Management Service

- Provides CRUD operations for devices.
- Supports assigning devices to users.
- Stores device information and user associations in a dedicated PostgreSQL database.

### 3.4 Monitoring Service

- Receives device measurements through RabbitMQ ingestion queues.
- Processes energy consumption measurements.
- Stores measurement data and hourly consumption information in a dedicated PostgreSQL database.
- Detects overconsumption situations.
- Generates notifications when a device exceeds its configured maximum consumption.
- Sends notification events to the Customer Support / WebSocket component through RabbitMQ.

Multiple Monitoring Service replicas are deployed using Docker Swarm to support parallel message processing.

### 3.5 Customer Support Service

The Customer Support Service provides application-level customer support functionality.

Its responsibilities include:

- Processing customer messages.
- Identifying common questions using a rule-based chatbot.
- Returning predefined responses when a message matches an existing rule.
- Forwarding messages that cannot be handled by the predefined rules for further assistance.
- Supporting communication between authenticated clients and the system administrator.

The chatbot uses keyword matching and conditional logic to recognize frequently asked questions and provide automatic responses.

The service also supports forwarding chat messages together with the sender's user identifier.

### 3.6 WebSocket Communication

WebSocket communication provides real-time delivery of messages and notifications between the backend and frontend.

Its responsibilities include:

- Delivering overconsumption notifications to the frontend.
- Supporting real-time chat communication.
- Forwarding chat messages to the appropriate active session.
- Distinguishing between chat messages and system notifications.
- Delivering notifications to the client associated with the affected device.

The frontend establishes a WebSocket connection to receive real-time events without repeatedly polling the backend.

### 3.7 Load Balancing Service

The Load Balancing Service distributes incoming device measurements across multiple Monitoring Service replicas.

Its responsibilities include:

- Consuming messages from the central `device-data-queue` in RabbitMQ.
- Discovering active Monitoring Service ingestion queues.
- Selecting the appropriate replica according to the configured load balancing strategy.
- Forwarding messages to the dedicated ingestion queue of the selected replica.
- Acknowledging the original message only after successful forwarding.

Two load balancing strategies are implemented:

**Rendezvous Hashing**

- Uses the device identifier and ingestion queue name to calculate a deterministic hash.
- Selects the queue with the highest hash value.
- Ensures that measurements belonging to the same device are consistently routed to the same Monitoring replica, as long as the available replicas remain unchanged.

**Least Backlog**

- Calculates the total backlog of each ingestion queue using the number of ready and unacknowledged messages.
- Selects the queue with the smallest backlog.
- Uses Rendezvous Hashing as a deterministic tie-breaking mechanism when queues have equal backlogs.

Round-robin distribution is not used.

### 3.8 API Gateway / Reverse Proxy

The API Gateway is implemented using Traefik.

- Acts as the single entry point for external HTTP requests.
- Routes requests to the appropriate backend microservice.
- Uses ForwardAuth middleware to delegate JWT validation to the Authentication Service.
- Forwards authenticated user information through HTTP headers.
- Provides routing for the frontend and backend services.

### 3.9 Frontend

The frontend is developed using React and TypeScript.

It provides:

- Separate interfaces for administrators and clients.
- Authentication and role-based navigation.
- User and device management functionality.
- Device consumption visualization.
- Real-time overconsumption notifications.
- Customer support chat functionality.

## 4. Project Structure

The project is organized into independent microservices:

```text
project/
├── auth-service/
├── user/
├── device/
├── monitoring/
├── customer-support/
├── load-balancer-service/
├── device-data-simulator/
├── Frontend/
├── traefik/
├── docker-compose.yml
├── docker-stack.yml
├── .env
└── README.md
```

Each backend service contains its own source code, configuration, and Dockerfile where applicable.

The `docker-compose.yml` file is used for building the application images, while `docker-stack.yml` defines the Docker Swarm deployment.

## 5. Prerequisites

To build and run the application, the following software is required:

- Docker Desktop
- Docker Engine with Docker Swarm support
- Git
- PowerShell (for the provided Windows commands)

Docker Swarm must be initialized before deployment.

## 6. Environment Configuration

Create a `.env` file in the project root directory and configure the required environment variables:

```env
DB_NAMEU=your_user_database_name
DB_NAMED=your_device_database_name
DB_NAMEAUTH=your_auth_database_name
DB_USER=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_jwt_secret
```

Replace the placeholder values with your local configuration.

The `.env` file contains local configuration and sensitive information and must not be committed to the Git repository.

### Loading environment variables in PowerShell

Docker Stack does not automatically load the `.env` file. Before deploying, load its variables into the current PowerShell session:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^([^#][^=]*)=(.*)$') {
        [System.Environment]::SetEnvironmentVariable(
            $matches[1],
            $matches[2],
            'Process'
        )
    }
}
```

Verify that the required variables are available:

```powershell
$env:DB_USER
$env:DB_NAMEU
$env:DB_NAMED
$env:DB_NAMEAUTH
```

## 7. Building and Running the Application

### 7.1 Clone the Repository

```bash
git clone https://gitlab.com/ds2026_30442_berecky_andra_stefana/ds2026_30442_berecky_andra_stefana_3.git

cd ds2026_30442_berecky_andra_stefana_3
```

Configure the `.env` file in the project root before deployment.

### 7.2 Initialize Docker Swarm

Initialize Docker Swarm if it has not already been initialized:

```powershell
docker swarm init
```

If Swarm is already active, this step can be skipped.

### 7.3 Build Docker Images

Build the application images using the Docker Compose build configuration:

```powershell
docker compose build
```

The image names and tags must match those referenced in `docker-stack.yml`.

### 7.4 Deploy the Application

After loading the environment variables and building the images, deploy the application:

```powershell
docker stack deploy -c docker-stack.yml ems
```

This command creates the services defined in the stack configuration.

### 7.5 Check the Deployment

Check the deployed services:

```powershell
docker stack services ems
```

Check the status of individual service tasks:

```powershell
docker service ps ems_monitoring-service
```

Check the application logs:

```powershell
docker service logs ems_monitoring-service
docker service logs ems_load-balancer-service
docker service logs ems_customer-support
```

### 7.6 Scaling Services

Docker Swarm allows services to be scaled manually.

For example, to scale the Monitoring Service to three replicas:

```powershell
docker service scale ems_monitoring-service=3
```

To check the number of running replicas:

```powershell
docker service ls
```

Docker Swarm also automatically replaces failed tasks to maintain the desired replica count.

Before reducing the number of Monitoring replicas, the ingestion queues associated with the replicas being removed should be checked and drained to avoid losing unprocessed messages.

### 7.7 Stopping the Application

To remove the deployed stack:

```powershell
docker stack rm ems
```

**Important:** Removing the stack stops and removes its services. Persistent database volumes should be preserved when stopping the application.

## 8. Application Access

After successful deployment, the following interfaces are available:

| Component | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Traefik Dashboard | http://localhost:8085 |
| RabbitMQ Management | http://localhost:15672 |
| Authentication Swagger | http://localhost:8080/auth-docs/swagger-ui/index.html |
| User Management Swagger | http://localhost:8080/user-docs/swagger-ui/index.html |
| Device Management Swagger | http://localhost:8080/device-docs/swagger-ui/index.html |

The WebSocket endpoint is exposed through the configured Traefik routing and is used by the frontend for real-time communication.

## 9. Database Architecture

The application uses separate PostgreSQL databases for the backend services:

- **Authentication Database:** Stores authentication information.
- **User Database:** Stores user profiles and personal information.
- **Device Database:** Stores energy consumption devices and their user associations.
- **Monitoring Database:** Stores device measurements, hourly consumption information, and monitored device information.

Each database runs in a separate Docker service and uses persistent storage.

The databases are accessed by their corresponding microservices and do not communicate directly with each other.

## 10. Message Broker Architecture

RabbitMQ is used for asynchronous communication between microservices.

It decouples device measurement ingestion, monitoring processing, and notification delivery.

The main queues and communication flows include:

- `device-data-queue`: Central queue receiving measurements from the Device Data Simulator.
- `ingest.queue.*`: Dedicated ingestion queues associated with Monitoring Service replicas.
- `notification-queue`: Used for forwarding overconsumption notification events.
- `device-sync-queue` and `monitoring-sync-queue`: Used for synchronization-related communication.

The Load Balancing Service consumes messages from the central device data queue, selects an active Monitoring ingestion queue, and forwards the original message.

Message acknowledgements and publisher confirms are used to improve message delivery reliability and prevent acknowledging the original message before successful forwarding.

## 11. Device Data Processing Flow

The device measurement processing workflow is:

1. The Device Data Simulator generates measurements for multiple devices.
2. Measurements are published to RabbitMQ.
3. The messages arrive in the central `device-data-queue`.
4. The Load Balancing Service consumes the messages.
5. The Load Balancing Service discovers the active Monitoring ingestion queues.
6. It selects a destination using the configured load balancing strategy.
7. The message is forwarded to the selected replica's ingestion queue.
8. The Monitoring Service replica processes the measurement.
9. The measurement and consumption information are stored in the Monitoring Database.
10. If the measured consumption exceeds the configured maximum, an overconsumption event is generated.
11. The notification is forwarded through the Customer Support / WebSocket component.
12. The affected client receives the notification in the frontend.

## 12. Real-Time Communication Flow

The system uses WebSockets to provide real-time communication between the frontend and backend.

### Overconsumption Notifications

1. The Monitoring Service detects that a device has exceeded its maximum consumption.
2. A notification event is published through RabbitMQ.
3. The Customer Support / WebSocket component receives the event.
4. The event is routed to the client associated with the affected device.
5. The frontend receives and displays the notification through its active WebSocket connection.

### Customer Support Chat

1. An authenticated client opens the chat interface in the frontend.
2. The client sends a message to the Customer Support Service.
3. The service checks whether the message matches one of the predefined chatbot rules.
4. If a rule matches, the chatbot returns a predefined response.
5. If no rule matches, the message is forwarded for further assistance.
6. Messages intended for the administrator include the client's user identifier.
7. The WebSocket communication component delivers messages to the appropriate active chat session.
8. The administrator can respond to the client through the same real-time communication channel.

## 13. Load Balancing and Fault Tolerance

The Load Balancing Service supports two distribution strategies:

- **Rendezvous Hashing:** Provides deterministic routing based on device identifiers and available ingestion queues.
- **Least Backlog:** Selects the Monitoring ingestion queue with the smallest number of pending and unacknowledged messages.

The strategy is configurable through the Load Balancer Service configuration.

Docker Swarm manages the deployment of multiple Monitoring Service replicas and maintains the desired number of running tasks.

The number of replicas can be adjusted manually according to the system workload.

When scaling down, pending messages should be processed before removing the corresponding ingestion queues.

## 14. Authentication and Authorization

The application uses JWT-based authentication.

The authentication workflow is:

1. The user submits login credentials through the frontend.
2. The Authentication Service validates the credentials.
3. A JWT token is generated and returned to the frontend.
4. The frontend includes the token in the Authorization header for protected requests.
5. Traefik forwards protected requests to the Authentication Service for token validation.
6. Access is controlled according to the authenticated user's role.

Administrators can access management functionality, while clients can access only their assigned devices and associated functionality.

## 15. Communication Protocols

The system uses multiple communication protocols depending on the interaction:

- **HTTP/REST:** Used for synchronous communication between the frontend, Traefik, and backend microservices.
- **RabbitMQ / AMQP:** Used for asynchronous communication, device measurement ingestion, service synchronization, and notification events.
- **WebSockets:** Used for persistent, bidirectional, real-time communication between the frontend and backend.
- **JDBC:** Used by backend services to communicate with their PostgreSQL databases.

JSON is used as the main data exchange format for REST requests, RabbitMQ messages, and real-time events.

## 16. Docker Deployment

The application is deployed using Docker Swarm.

The deployment includes:

- Authentication Service
- User Management Service
- Device Management Service
- Monitoring Service replicas
- Customer Support Service
- Load Balancing Service
- Device Data Simulator
- Authentication PostgreSQL Database
- User PostgreSQL Database
- Device PostgreSQL Database
- Monitoring PostgreSQL Database
- RabbitMQ
- Traefik Reverse Proxy
- Frontend

The services communicate through a Docker overlay network.

Docker Swarm provides service orchestration, replica management, and automatic replacement of failed tasks.

The deployment configuration is defined in `docker-stack.yml`.

## 17. Assignment 3 Implementation Summary

The third assignment extends the original Energy Management System with the following features:

- WebSocket-based real-time overconsumption notifications.
- Customer support chatbot with predefined rule-based responses.
- Real-time client-to-administrator chat communication.
- RabbitMQ-based asynchronous communication.
- A dedicated Load Balancing Service.
- Rendezvous Hashing and Least Backlog distribution strategies.
- Dedicated ingestion queues for Monitoring Service replicas.
- Docker Swarm deployment and service scaling.

These additions improve the scalability, responsiveness, and reliability of the Energy Management System.
