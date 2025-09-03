# GlobalBooks Orders Service - Docker Setup

This document describes how to run the Orders Service using Docker and Docker Compose.

## Prerequisites

- Docker Desktop installed and running
- Maven 3.6+ installed
- Java 11+ installed

## Quick Start

### Option 1: Using the provided scripts (Recommended)

#### Windows (Command Prompt)
```bash
build-and-run-docker.bat
```

#### Windows (PowerShell)
```powershell
.\build-and-run-docker.ps1
```

### Option 2: Manual steps

1. **Build the application:**
   ```bash
   mvn clean package -DskipTests
   ```

2. **Build Docker image:**
   ```bash
   docker build -t globalbooks-orders-service .
   ```

3. **Run with Docker Compose:**
   ```bash
   docker-compose up -d
   ```

## Docker Compose Files

### Development (`docker-compose.yml`)
- Uses H2 in-memory database
- Orders service only
- Suitable for development and testing

### Production (`docker-compose.prod.yml`)
- Uses PostgreSQL database
- Includes RabbitMQ for message queuing
- Production-ready configuration

## Service URLs

- **Orders Service API:** http://localhost:8081/orders
- **H2 Console (Dev):** http://localhost:8081/orders/h2-console
- **RabbitMQ Management (Prod):** http://localhost:15672

## Docker Commands

### View logs
```bash
# Development
docker-compose logs -f orders-service

# Production
docker-compose -f docker-compose.prod.yml logs -f orders-service
```

### Stop services
```bash
# Development
docker-compose down

# Production
docker-compose -f docker-compose.prod.yml down
```

### Rebuild and restart
```bash
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```

## Environment Variables

The service can be configured using environment variables:

- `SPRING_PROFILES_ACTIVE`: Active Spring profile (docker/prod)
- `SERVER_PORT`: Service port (default: 8081)
- `SPRING_DATASOURCE_URL`: Database connection URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password
- `SPRING_RABBITMQ_HOST`: RabbitMQ host
- `SPRING_RABBITMQ_PORT`: RabbitMQ port
- `SPRING_RABBITMQ_USERNAME`: RabbitMQ username
- `SPRING_RABBITMQ_PASSWORD`: RabbitMQ password

## Production Deployment

To deploy to production:

```bash
deploy-production.bat
```

This will:
1. Build the application
2. Create a production Docker image
3. Start the production environment with PostgreSQL and RabbitMQ

## Troubleshooting

### Port conflicts
If port 8081 is already in use, change the port mapping in docker-compose.yml:
```yaml
ports:
  - "8082:8081"  # Maps host port 8082 to container port 8081
```

### Database connection issues
- Ensure PostgreSQL container is running: `docker-compose ps`
- Check logs: `docker-compose logs postgres`
- Verify network connectivity: `docker network ls`

### Memory issues
Adjust JVM memory settings in Dockerfile:
```dockerfile
ENV JAVA_OPTS="-Xmx1g -Xms512m"
```

## Health Checks

The service includes health checks that can be accessed at:
- http://localhost:8081/orders/actuator/health

## Monitoring

- **Application logs:** `docker-compose logs -f orders-service`
- **Database logs:** `docker-compose logs -f postgres`
- **Message queue logs:** `docker-compose logs -f rabbitmq` 