# GlobalBooks Shipping Service - Docker Setup

This document provides instructions for running the GlobalBooks Shipping Service using Docker and Docker Compose.

## Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+
- At least 2GB of available RAM
- Ports 8082, 5672, 15672 available

## Quick Start (Development)

### 1. Build and Run

```bash
# Navigate to shipping-service directory
cd shipping-service

# Build and start all services
docker-compose up --build

# Or run in background
docker-compose up -d --build
```

### 2. Access Services

- **Shipping Service API**: http://localhost:8082
- **Shipping Service Health**: http://localhost:8082/actuator/health
- **Swagger UI**: http://localhost:8082/swagger-ui.html
- **H2 Console**: http://localhost:8082/h2-console
- **RabbitMQ Management**: http://localhost:15672 (guest/guest)

### 3. Stop Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

## Production Deployment

### 1. Production Setup

```bash
# Use production configuration
docker-compose -f docker-compose.prod.yml up -d --build
```

### 2. Production Features

- PostgreSQL database instead of H2
- Enhanced security settings
- Resource limits and reservations
- Production logging levels
- Health checks and monitoring

## Service Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│  Shipping       │    │  RabbitMQ       │    │  H2 Database    │
│  Service        │◄──►│  Message Queue  │    │  (Development)  │
│  Port: 8082     │    │  Port: 5672     │    │  Port: 1521     │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## Configuration

### Environment Variables

Key configuration options can be modified in the `docker-compose.yml` file:

- **Database**: H2 in-memory for development
- **Message Queue**: RabbitMQ with management UI
- **Ports**: Configurable via environment variables
- **Logging**: DEBUG level for development

### Customization

1. **Port Mapping**: Modify the ports section in docker-compose.yml
2. **Environment Variables**: Update the environment section
3. **Resource Limits**: Adjust memory and CPU limits
4. **Volumes**: Configure persistent storage

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   ```bash
   # Check what's using the port
   netstat -tulpn | grep :8082
   # Stop conflicting service or change port
   ```

2. **Container Won't Start**
   ```bash
   # Check logs
   docker-compose logs shipping-service
   # Check container status
   docker-compose ps
   ```

3. **Database Connection Issues**
   ```bash
   # Verify database is running
   docker-compose ps postgres
   # Check database logs
   docker-compose logs postgres
   ```

### Health Checks

All services include health checks:

```bash
# Check service health
curl http://localhost:8082/actuator/health

# Check RabbitMQ health
docker exec globalbooks-rabbitmq rabbitmq-diagnostics ping
```

## Development Workflow

### 1. Code Changes

```bash
# After making code changes
docker-compose build shipping-service
docker-compose up -d shipping-service
```

### 2. Database Reset

```bash
# Reset H2 database (development)
docker-compose restart shipping-service

# Reset PostgreSQL (production)
docker-compose -f docker-compose.prod.yml down -v
docker-compose -f docker-compose.prod.yml up -d
```

### 3. Logs and Debugging

```bash
# Follow logs
docker-compose logs -f shipping-service

# Access container shell
docker exec -it globalbooks-shipping-service /bin/bash
```

## Integration

The shipping service is configured to integrate with:

- **Orders Service**: Port 8081
- **Payments Service**: Port 8080  
- **Catalog Service**: Port 8083

Update the integration URLs in the environment variables if these services run on different ports.

## Security Notes

- **Development**: Basic security with H2 console enabled
- **Production**: OAuth2 JWT validation, secure credentials
- **Network**: Isolated Docker network for service communication
- **Volumes**: Persistent storage for production data

## Performance Tuning

### Resource Allocation

```yaml
deploy:
  resources:
    limits:
      memory: 1G
      cpus: '0.5'
    reservations:
      memory: 512M
      cpus: '0.25'
```

### JVM Options

```bash
JAVA_OPTS=-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport
```

## Support

For issues or questions:
1. Check the logs: `docker-compose logs`
2. Verify container status: `docker-compose ps`
3. Check health endpoints: `/actuator/health`
4. Review configuration in `docker-compose.yml` 