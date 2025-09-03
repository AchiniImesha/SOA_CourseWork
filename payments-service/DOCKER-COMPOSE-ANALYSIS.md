# Payment Service - Docker Compose Deep Analysis

## 🏗️ **Architecture Overview**

The Payment Service Docker setup implements a **microservices architecture** with comprehensive infrastructure components:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Nginx Proxy   │    │  Payment API    │    │   PostgreSQL    │
│   (Port 80/443) │◄──►│  (Port 8080)    │◄──►│   (Port 5432)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                │                       │
                                ▼                       ▼
                       ┌─────────────────┐    ┌─────────────────┐
                       │    RabbitMQ     │    │      Redis      │
                       │  (Port 5672)    │    │   (Port 6379)   │
                       └─────────────────┘    └─────────────────┘
                                │                       │
                                ▼                       ▼
                       ┌─────────────────┐    ┌─────────────────┐
                       │   Prometheus    │    │     Grafana     │
                       │  (Port 9090)    │    │   (Port 3000)   │
                       └─────────────────┘    └─────────────────┘
                                │                       │
                                ▼                       ▼
                       ┌─────────────────┐
                       │     Jaeger      │
                       │  (Port 16686)   │
                       └─────────────────┘
```

## 🔧 **Core Services Analysis**

### 1. **Payment Service (Main Application)**

#### **Dockerfile Features:**
- **Multi-stage build** for optimized production image
- **Security-first approach** with non-root user
- **JVM optimization** with G1GC and memory settings
- **Health checks** for container monitoring
- **Minimal base image** (OpenJDK 11 slim)

#### **Key Configuration:**
```yaml
environment:
  - SPRING_PROFILES_ACTIVE=docker/production
  - SERVER_PORT=8080
  - JAVA_OPTS=-Xmx512m -Xms256m -XX:+UseG1GC
  - PAYMENT_PROCESSING_TIMEOUT=30000
  - PAYMENT_MAX_AMOUNT=10000.00
```

#### **Resource Management:**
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

### 2. **PostgreSQL Database**

#### **Configuration Details:**
- **Version**: PostgreSQL 13 Alpine (lightweight)
- **Database**: `globalbooks_payments`
- **User**: `payments_user`
- **Password**: `payments_password`
- **Port**: 5432

#### **Production Optimizations:**
```yaml
environment:
  - POSTGRES_SHARED_PRELOAD_LIBRARIES=pg_stat_statements
  - POSTGRES_INITDB_ARGS=--encoding=UTF-8 --lc-collate=C --lc-ctype=C
```

#### **Health Checks:**
```yaml
healthcheck:
  test: ["CMD-SHELL", "pg_isready -U payments_user -d globalbooks_payments"]
  interval: 10s
  timeout: 5s
  retries: 5
```

### 3. **RabbitMQ Message Queue**

#### **Features:**
- **Management UI** accessible on port 15672
- **Virtual Host**: `payments`
- **User**: `payments_user`
- **Password**: `payments_password`

#### **Configuration:**
```yaml
environment:
  - RABBITMQ_DEFAULT_VHOST=payments
  - RABBITMQ_ERLANG_COOKIE=SWQOKODSQALRPCLNMEQG
  - RABBITMQ_NODE_NAME=rabbit@localhost
```

### 4. **Redis Cache**

#### **Features:**
- **Password protected**: `redis_password`
- **Persistence**: AOF (Append Only File)
- **Memory management**: LRU eviction policy

#### **Production Settings:**
```yaml
command: redis-server --appendonly yes --requirepass redis_password --maxmemory 256mb --maxmemory-policy allkeys-lru
```

### 5. **Monitoring Stack**

#### **Prometheus:**
- **Port**: 9090
- **Metrics collection** from Spring Boot Actuator
- **Data retention**: 200 hours
- **Lifecycle management** enabled

#### **Grafana:**
- **Port**: 3000
- **Admin credentials**: admin/admin123
- **Dashboard provisioning** from mounted volumes
- **Datasource auto-configuration**

#### **Jaeger:**
- **Port**: 16686 (UI)
- **Port**: 14268 (Collector)
- **Distributed tracing** for payment flows

## 🌐 **Network Architecture**

### **Custom Network Configuration:**
```yaml
networks:
  globalbooks-network:
    driver: bridge
    ipam:
      config:
        - subnet: 172.20.0.0/16
```

### **Service Communication:**
- **Internal communication** via service names
- **Isolated network** for security
- **Port mapping** only for external access

## 📊 **Volume Management**

### **Persistent Data:**
```yaml
volumes:
  postgres_data:      # Database persistence
  rabbitmq_data:      # Message queue data
  redis_data:         # Cache persistence
  payment_data:       # Application data
  nginx_logs:         # Proxy logs
  prometheus_data:    # Metrics storage
  grafana_data:       # Dashboard configurations
```

### **Host Mounts:**
```yaml
volumes:
  - ./logs:/app/logs:rw          # Application logs
  - ./config:/app/config:ro      # Configuration files
  - ./monitoring:/etc/prometheus # Monitoring configs
```

## 🔒 **Security Features**

### **Container Security:**
- **Non-root user** execution
- **Read-only config** mounts where possible
- **Resource limits** to prevent DoS attacks
- **Network isolation** via custom bridge

### **Authentication:**
- **Database**: Username/password authentication
- **RabbitMQ**: Virtual host isolation
- **Redis**: Password protection
- **JWT tokens** for API security (production)

## 📈 **Performance Optimizations**

### **JVM Settings:**
```bash
# Development
JAVA_OPTS=-Xmx512m -Xms256m -XX:+UseG1GC -XX:MaxGCPauseMillis=200

# Production
JAVA_OPTS=-Xmx1g -Xms512m -XX:+UseG1GC -XX:MaxGCPauseMillis=100 -XX:+UseStringDeduplication
```

### **Database Optimization:**
- **Connection pooling**: 20 connections
- **Batch processing**: 25 records per batch
- **Query optimization**: pg_stat_statements enabled

### **Caching Strategy:**
- **Redis**: 256MB memory limit
- **LRU eviction**: Efficient memory management
- **Persistence**: Data survives container restarts

## 🚀 **Deployment Strategies**

### **Development Environment:**
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f payments-service

# Scale services
docker-compose up -d --scale payments-service=2
```

### **Production Environment:**
```bash
# Production deployment
docker-compose -f docker-compose.prod.yml up -d

# With resource constraints
docker-compose -f docker-compose.prod.yml up -d --scale payments-service=3
```

### **Blue-Green Deployment:**
```bash
# Deploy new version
docker-compose -f docker-compose.prod.yml up -d --no-deps payments-service

# Rollback if needed
docker-compose -f docker-compose.prod.yml rollback payments-service
```

## 📋 **Service Dependencies**

### **Dependency Chain:**
```
payments-service
├── postgres (database)
├── rabbitmq (message queue)
├── redis (cache)
└── nginx (proxy)

monitoring stack
├── prometheus (metrics)
├── grafana (visualization)
└── jaeger (tracing)
```

### **Health Check Dependencies:**
- **Service startup** waits for database readiness
- **Health checks** ensure service availability
- **Graceful shutdown** with proper cleanup

## 🔍 **Monitoring & Observability**

### **Metrics Collection:**
- **Spring Boot Actuator** endpoints
- **Prometheus** scraping every 30 seconds
- **Custom business metrics** for payment processing

### **Logging Strategy:**
- **Structured logging** with consistent format
- **Log aggregation** via mounted volumes
- **Log levels** configurable per environment

### **Tracing:**
- **Distributed tracing** with Jaeger
- **Request correlation** across services
- **Performance bottleneck** identification

## 🛠️ **Troubleshooting Guide**

### **Common Issues:**

#### **1. Service Won't Start:**
```bash
# Check container logs
docker-compose logs payments-service

# Verify dependencies
docker-compose ps

# Check resource usage
docker stats
```

#### **2. Database Connection Issues:**
```bash
# Test database connectivity
docker exec -it globalbooks-payments-postgres psql -U payments_user -d globalbooks_payments

# Check database logs
docker-compose logs postgres
```

#### **3. Memory Issues:**
```bash
# Monitor memory usage
docker stats --no-stream

# Adjust JVM settings in docker-compose.yml
JAVA_OPTS=-Xmx2g -Xms1g
```

### **Debug Commands:**
```bash
# Enter container shell
docker exec -it globalbooks-payments-service /bin/bash

# View service health
curl http://localhost:8080/payments/health

# Check network connectivity
docker network inspect globalbooks_globalbooks-network
```

## 📚 **Best Practices Implemented**

### **1. Security:**
- ✅ Non-root user execution
- ✅ Network isolation
- ✅ Resource limits
- ✅ Read-only mounts

### **2. Performance:**
- ✅ Multi-stage builds
- ✅ JVM optimization
- ✅ Connection pooling
- ✅ Caching strategy

### **3. Reliability:**
- ✅ Health checks
- ✅ Restart policies
- ✅ Volume persistence
- ✅ Dependency management

### **4. Monitoring:**
- ✅ Metrics collection
- ✅ Log aggregation
- ✅ Distributed tracing
- ✅ Alerting capabilities

## 🎯 **Next Steps & Improvements**

### **Immediate Enhancements:**
1. **SSL/TLS configuration** for production
2. **Backup strategies** for persistent data
3. **Load balancing** configuration
4. **Auto-scaling** policies

### **Advanced Features:**
1. **Service mesh** integration (Istio)
2. **Kubernetes** deployment manifests
3. **CI/CD pipeline** integration
4. **Disaster recovery** procedures

### **Security Hardening:**
1. **Secrets management** (HashiCorp Vault)
2. **Network policies** (Calico)
3. **Runtime security** (Falco)
4. **Vulnerability scanning** (Trivy)

This Docker Compose setup provides a **production-ready, scalable, and maintainable** infrastructure for the Payment Service with comprehensive monitoring, security, and performance optimizations. 