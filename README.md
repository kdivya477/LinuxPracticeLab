# Linux Practice Lab

A full-stack Linux system monitoring and administration platform built with React, TypeScript, Java Spring Boot, PostgreSQL, Docker, and Ubuntu Linux.

## Project Overview

Linux Practice Lab is a hands-on system monitoring platform designed to help users understand Linux system performance, monitor processes, and explore system administration concepts through a web-based dashboard.

The application combines a modern frontend, a secure REST API, a PostgreSQL database, and a dedicated Ubuntu monitoring agent.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, TypeScript, Vite |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| Authentication | Spring Security, JWT |
| Monitoring | Ubuntu Linux, Python, Flask |
| Containerization | Docker, Docker Compose |
| Build tools | Maven, npm |
| Version control | Git, GitHub |

## Features

- User registration and login
- JWT-based authentication
- Role-based access control for users and administrators
- System monitoring dashboard
- CPU and memory monitoring
- Disk usage monitoring
- Network information and traffic monitoring
- Running process monitoring
- Ubuntu virtual machine metrics integration
- REST API architecture
- Docker-based application deployment

## Architecture

```text
             React + TypeScript
                    |
                    | REST API
                    v
          Java Spring Boot Backend
                    |
          +---------+---------+
          |                   |
          v                   v
     PostgreSQL          Ubuntu Agent
                              |
                              v
                        Ubuntu Linux VM
                        CPU / Memory
                        Disk / Network
                        Processes

       Docker Compose manages:
       Frontend + Backend + Database
```

## Project Structure

```text
LinuxPracticeLab/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
├── frontend/
│   ├── src/
│   ├── public/
│   ├── Dockerfile
│   └── package.json
├── docker-compose.yml
├── .gitignore
└── README.md
```

## Run the Application

### Prerequisites

- Docker Desktop
- Git
- Ubuntu Linux VM for live Ubuntu monitoring

### 1. Clone the repository

```bash
git clone https://github.com/kdivya477/LinuxPracticeLab.git
cd LinuxPracticeLab
```

### 2. Configure environment variables

Create a `.env` file in the project root.

Configure the variables required by `docker-compose.yml`:

```env
POSTGRES_USER=your_database_username
POSTGRES_PASSWORD=your_secure_database_password
UBUNTU_AGENT_TOKEN=your_secure_agent_token
```

Never commit `.env` or expose credentials publicly.

### 3. Start the application

```bash
docker compose up -d --build
```

### 4. Access the application

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Backend health: http://localhost:8080/api/health

### 5. Stop the application

```bash
docker compose down
```

Database data is stored in a Docker volume. Do not use `docker compose down -v` unless you intentionally want to remove that volume.

## Ubuntu Monitoring Agent

The project includes a Python Flask monitoring agent running inside an Ubuntu virtual machine.

The agent provides system metrics through protected API endpoints.

- Health endpoint: `/health`
- Metrics endpoint: `/api/metrics`

The metrics endpoint requires the configured agent token.

The Spring Boot backend retrieves these metrics and makes them available to the authenticated frontend.

For Ubuntu integration, configure the agent URL and token in the Docker Compose environment to match your VM and local configuration.

## Security

Security features include:

- JWT-based authentication
- Spring Security configuration
- BCrypt password hashing
- Role-based authorization
- Protected monitoring endpoints
- Token-protected Ubuntu monitoring agent
- Environment-based configuration for secrets
- Git ignore rules for sensitive files

The monitoring agent is designed for read-only system monitoring and does not expose unrestricted shell execution.

## Testing and Build Verification

The project has been checked with:

- Maven backend tests
- ESLint frontend checks
- TypeScript compilation
- Vite production build
- Docker Compose container health checks
- Ubuntu monitoring API integration

## Future Improvements

- AWS cloud deployment
- CI/CD automation with GitHub Actions
- Expanded backend and frontend automated tests
- Frontend bundle optimization
- Enhanced monitoring visualizations
- Additional Linux administration features
- Centralized logging and monitoring

## Author

**Divya**

GitHub: https://github.com/kdivya477

Project Repository: https://github.com/kdivya477/LinuxPracticeLab

---

*Built as a practical learning and portfolio project focused on Linux monitoring, cybersecurity fundamentals, backend development, and cloud technologies.*
