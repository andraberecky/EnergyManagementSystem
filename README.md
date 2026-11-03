# DS2026_30442_Berecky_Andra_Stefana_Assignment_1

# Energy Management System

## 1. Project Description

The Energy Management System is a distributed web application designed to manage users and energy consumption devices.

The application supports two roles:

- **Administrator:** Can manage users, devices, and assign devices to users.
- **Client:** Can view the devices assigned to their account.

The system follows a microservices architecture. Each backend microservice has its own PostgreSQL database, while Traefik acts as a reverse proxy, routing requests and handling authentication validation.

## 2. Technologies Used

| Component | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Security | Spring Security, JWT, BCrypt |
| Frontend | React, TypeScript, Vite |
| Database | PostgreSQL |
| API Documentation | Swagger / OpenAPI |
| Reverse Proxy | Traefik |
| Web Server | Nginx |
| Containerization | Docker, Docker Compose |

## 3. System Architecture

The application consists of the following components:

### Authentication Service

- Handles user registration and login.
- Validates user credentials.
- Hashes passwords using BCrypt.
- Generates and validates JWT tokens.

### User Management Service

- Manages user information.
- Provides CRUD operations for users.
- Stores user data in a dedicated PostgreSQL database.

### Device Management Service

- Provides CRUD operations for devices.
- Supports assigning devices to users.
- Stores device information and associations in a dedicated PostgreSQL database.

### API Gateway / Reverse Proxy

- Implemented using Traefik.
- Acts as the single entry point for external API requests.
- Routes HTTP requests to the appropriate microservice.
- Uses ForwardAuth middleware to delegate JWT validation and authorization to the Authentication Service.
- Forwards authenticated user information through HTTP headers.
- 
### Frontend

- Developed using React and TypeScript.
- Provides separate interfaces for administrators and clients.
- Supports authentication and role-based navigation.
- Allows administrators to manage users and devices.
- Allows clients to view their assigned devices.

## 4. Project Structure

```text
project/
├── auth-service/       # Authentication microservice
├── user/               # User management microservice
├── device/             # Device management microservice
├── Frontend/           # React frontend
├── traefik/            # Traefik configuration
├── docker-compose.yml  # Docker services configuration
├── .env                # Environment variables
└── README.md
```

## 5. Prerequisites

To run the application, install:

- Docker Desktop
- Git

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

## 7. Running the Application

Clone the repository:

```bash
git clone https://gitlab.com/ds2026_30442_berecky_andra_stefana/ds2026_30442_berecky_andra_stefana_1.git

cd ds2026_30442_berecky_andra_stefana_1
```

Make sure the `.env` file is configured, then build and start all services:

```bash
docker compose up -d --build
```

Check the status of the containers:

```bash
docker compose ps
```

To stop the application:

```bash
docker compose down
```

## 8. Application Access

After starting the application, the following interfaces are available:

| Component | URL |
|---|---|
| Frontend | [http://localhost:5173](http://localhost:5173) |
| Authentication Swagger | [http://localhost:8080/auth-docs/swagger-ui/index.html](http://localhost:8080/auth-docs/swagger-ui/index.html) |
| User Management Swagger | [http://localhost:8080/user-docs/swagger-ui/index.html](http://localhost:8080/user-docs/swagger-ui/index.html) |
| Device Management Swagger | [http://localhost:8080/device-docs/swagger-ui/index.html](http://localhost:8080/device-docs/swagger-ui/index.html) |

## 9. Database Architecture

The application uses three separate PostgreSQL databases:

- **Authentication Database:** Stores user credentials and authentication information.
- **User Database:** Stores user profiles and personal information.
- **Device Database:** Stores energy consumption devices and their user associations.

Each database runs in a separate Docker container.

## 10. Authentication and Authorization

The application uses JWT-based authentication.

The authentication workflow is:

1. The user submits login credentials through the frontend.
2. The Authentication Service validates the credentials.
3. A JWT token is generated and returned to the frontend.
4. The frontend includes the token in the Authorization header for protected requests.
5. Traefik forwards protected requests to the Authentication Service for token validation.
6. Access is controlled according to the authenticated user's role.

Administrators can access management functionality, while clients can access only their assigned devices.

## 11. API Documentation

Each backend microservice provides interactive API documentation using Swagger / OpenAPI.

Swagger UI allows users to:

- Explore available REST endpoints.
- Inspect request parameters and response formats.
- Authorize requests using a JWT token.
- Execute API requests directly from the browser.

## 12. Docker Deployment

The application is containerized using Docker Compose.

The deployment includes:

- Authentication Service
- User Management Service
- Device Management Service
- Authentication PostgreSQL Database
- User PostgreSQL Database
- Device PostgreSQL Database
- Traefik Reverse Proxy
- Frontend

All services are connected through a Docker network and communicate using their internal service names.

## 13. Communication Protocols

The system uses HTTP for communication between the frontend, reverse proxy and backend microservices.

- Frontend communicates with Traefik using HTTP REST requests.
- Traefik communicates with backend microservices using HTTP.
- Traefik uses ForwardAuth to validate protected requests through the Authentication Service.
- Authentication Service communicates with User and Device Services through HTTP REST requests.
- Each backend microservice communicates with its own PostgreSQL database using JDBC.
- The databases do not communicate directly with each other.

JSON is used as the main data exchange format for REST API requests and responses.