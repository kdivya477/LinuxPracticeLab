# Linux Practice Lab

A full-stack Linux system monitoring and administration platform built using **React, TypeScript, Java Spring Boot, PostgreSQL, Docker, and Ubuntu Linux**.

[![GitHub](https://img.shields.io/badge/GitHub-Repository-black?logo=github)](https://github.com/kdivya477/LinuxPracticeLab)
[![React](https://img.shields.io/badge/Frontend-React-blue?logo=react)](https://react.dev/)
[![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot-green?logo=springboot)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Containerization-Docker-blue?logo=docker)](https://www.docker.com/)

## Project Overview

Linux Practice Lab is a web-based Linux monitoring and administration platform designed to demonstrate practical knowledge of Linux system administration, full-stack development, backend security, and containerization.

It combines a React frontend, a secure Spring Boot REST API, a PostgreSQL database, and a Python-based monitoring agent running inside an Ubuntu virtual machine.

Users can access a dashboard to monitor system performance, inspect processes, and view live metrics collected from the Ubuntu environment.

## Key Features

- User registration and login
- JWT-based authentication
- Role-based access control for users and administrators
- System monitoring dashboard
- CPU and memory usage monitoring
- Disk usage information
- Network information and monitoring
- Running process monitoring
- Live Ubuntu virtual machine metrics integration
- Performance charts and visualizations
- Protected REST API endpoints
- Docker-based application deployment

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, TypeScript, Vite |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| Authentication | Spring Security, JWT |
| Password Security | BCrypt |
| Monitoring Agent | Python, Flask |
| Operating System | Ubuntu Linux |
| Containerization | Docker, Docker Compose |
| Backend Build | Maven |
| Frontend Build | npm |
| Version Control | Git, GitHub |

## System Architecture

```text
                 React + TypeScript
                        |
                        | REST API
                        |
                        v
              Java Spring Boot Backend
                        |
             +----------+----------+
             |                     |
             v                     v
         PostgreSQL          Ubuntu Agent
                                   |
                                   v
                             Ubuntu Linux VM
                                   |
                   +---------------+---------------+
                   |       |       |       |       |
                  CPU   Memory   Disk   Network  Processes

             Docker Compose manages:
             Frontend + Backend + Database
```

### How the application works

1. Users interact with the React dashboard.
2. The frontend communicates with the Spring Boot backend through REST APIs.
3. Spring Security validates authentication and authorization.
4. PostgreSQL stores application data.
5. The backend communicates with the protected Ubuntu monitoring agent.
6. The agent collects Linux system metrics and returns them to the backend.
7. The dashboard displays the collected monitoring information.

## Project Structure

```text
LinuxPracticeLab/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   └── services/
│   ├── public/
│   ├── Dockerfile
│   └── package.json
│
├── docker-compose.yml
├── .env
├── .gitignore
└── README.md
```

> The `.env` file is created locally and must not be committed to GitHub.

## Getting Started

### Prerequisites

- macOS, Linux, or Windows
- Git
- Docker Desktop or Docker Engine with Docker Compose
- Ubuntu Linux virtual machine (required for live Ubuntu monitoring)

### 1. Clone the repository

```bash
git clone https://github.com/kdivya477/LinuxPracticeLab.git

cd LinuxPracticeLab
```

### 2. Configure environment variables

Create a `.env` file in the project root.

Add the environment variables required by Docker Compose:

```env
POSTGRES_USER=your_database_username
POSTGRES_PASSWORD=your_secure_database_password
UBUNTU_AGENT_TOKEN=your_secure_agent_token
```

Use strong credentials and keep this file private.

The Ubuntu agent token must match the token configured inside the Ubuntu virtual machine.

### 3. Start the application

From the project root, run:

```bash
docker compose up -d --build
```

Check the running containers:

```bash
docker compose ps
```

### 4. Access the application

| Service | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Backend | http://localhost:8080 |
| Backend Health | http://localhost:8080/api/health |

### 5. View application logs

```bash
docker compose logs -f
```

To view backend logs only:

```bash
docker compose logs -f backend
```

### 6. Stop the application

```bash
docker compose down
```

The PostgreSQL database uses a persistent Docker volume. Avoid `docker compose down -v` unless you intentionally want to delete the database volume and its stored data.

## Ubuntu Monitoring Agent

The project includes a Python Flask monitoring agent running inside an Ubuntu virtual machine.

The agent collects system information and exposes protected endpoints.

### Monitoring information

- Hostname and operating system
- CPU usage
- Memory usage
- Disk usage
- Network information
- Running processes
- System uptime

### Agent endpoints

| Endpoint | Purpose |
|---|---|
| `/health` | Agent health check |
| `/api/metrics` | Protected system metrics |

The metrics endpoint requires the configured `X-Agent-Token` authentication header.

The Spring Boot backend retrieves the metrics and makes them available to the frontend.

**Important:** For live monitoring, the Ubuntu VM must be running, the Flask agent must be active, and the backend must be able to reach the VM's configured IP address and port.

## Security Implementation

Security features implemented in this project include:

- Spring Security authentication
- JWT-based session authentication
- BCrypt password hashing
- Role-based access control
- Protected backend API endpoints
- Token-protected Ubuntu monitoring agent
- Environment-based secret configuration
- Git ignore rules for sensitive files

The Ubuntu monitoring agent is designed for read-only system monitoring and does not provide unrestricted shell execution.

## Testing and Build Verification

The project has been verified using:

| Verification | Result |
|---|---|
| Backend Maven tests | Passed |
| Frontend ESLint checks | Passed |
| TypeScript compilation | Passed |
| Vite production build | Passed |
| Docker container health checks | Passed |
| Ubuntu metrics integration | Working |

The backend test suite currently includes a passing application context test. Additional automated tests can be added as the project evolves.

## Future Improvements

- Free-tier cloud or alternative deployment
- GitHub Actions CI/CD automation
- Expanded automated backend and frontend tests
- Enhanced monitoring visualizations
- Additional Linux administration features
- Centralized logging and monitoring
- Improved documentation and screenshots

## Learning Outcomes

This project demonstrates practical experience with:

- Linux system administration
- REST API development
- Full-stack application development
- Authentication and authorization
- Database integration
- Docker and container orchestration
- Ubuntu system monitoring
- Git and GitHub workflows

## Author

**Divya**

GitHub: https://github.com/kdivya477

Project Repository: https://github.com/kdivya477/LinuxPracticeLab

---

*Built as a hands-on learning and portfolio project focused on Linux monitoring, cybersecurity fundamentals, backend development, and DevOps technologies.*
