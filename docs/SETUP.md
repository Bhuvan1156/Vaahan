# Setup and Configuration Guide

## Prerequisites

### Required Software

1. **Java Development Kit (JDK)**
   - Version: 17 or higher
   - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
   - Verify: `java -version`

2. **Apache Maven**
   - Version: 3.6 or higher
   - Download: [Maven Download](https://maven.apache.org/download.cgi)
   - Verify: `mvn -version`

3. **PostgreSQL**
   - Version: 12 or higher
   - Download: [PostgreSQL Download](https://www.postgresql.org/download/)
   - Verify: `psql --version`

4. **IDE (Optional but Recommended)**
   - IntelliJ IDEA
   - Eclipse
   - VS Code with Java extensions

### System Requirements

- **OS**: Windows 10+, Linux, or macOS
- **RAM**: Minimum 4GB (8GB recommended)
- **Disk Space**: At least 2GB free space
- **Network**: Internet connection for Maven dependencies

## Step-by-Step Setup

### 1. Database Configuration

#### Create Database

```sql
-- Connect to PostgreSQL
psql -U postgres

-- Create database
CREATE DATABASE vahaan_treasury;

-- Verify creation
\l
```

#### Configure Database Connection

Edit `treasury-service/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/vahaan_treasury
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 2. Build the Project

```bash
# Navigate to project root
cd vahaan-connect

# Clean and build all modules
mvn clean install

# Skip tests (if needed)
mvn clean install -DskipTests
```

### 3. Start Services

Services must be started in the following order:

#### Step 1: Discovery Server

```bash
cd discovery-server
mvn spring-boot:run
```

**Verify:** Open browser to `http://localhost:8761` - Eureka dashboard should be visible.

#### Step 2: API Gateway

```bash
cd api-gateway
mvn spring-boot:run
```

**Verify:** Check logs for "Started ApiGatewayApplication"

#### Step 3: Treasury Service

```bash
cd treasury-service
mvn spring-boot:run
```

**Verify:** 
- Check logs for "Started TreasuryServiceApplication"
- Access Swagger UI: `http://localhost:8081/swagger-ui.html`

#### Step 4: Compliance Service

```bash
cd compliance-service
mvn spring-boot:run
```

**Verify:** Check logs for "Started ComplianceServiceApplication"

#### Step 5: User Service

```bash
cd user-service
mvn spring-boot:run
```

**Verify:** Check logs for "Started UserServiceApplication"

### 4. Verify Service Registration

1. Open Eureka Dashboard: `http://localhost:8761`
2. Verify all services are registered:
   - `API-GATEWAY`
   - `TREASURY-SERVICE`
   - `COMPLIANCE-SERVICE`
   - `USER-SERVICE`

## Configuration Files

### Discovery Server

**File:** `discovery-server/src/main/resources/application.properties`

```properties
server.port=8761
eureka.client.register-with-eureka=false
eureka.client.fetch-registry=false
```

### API Gateway

**File:** `api-gateway/src/main/resources/application.properties`

```properties
server.port=8080
spring.application.name=api-gateway
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

# Routes
spring.cloud.gateway.routes[0].id=treasury-service
spring.cloud.gateway.routes[0].uri=lb://treasury-service
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/v1/treasury/**

spring.cloud.gateway.routes[1].id=compliance-service
spring.cloud.gateway.routes[1].uri=lb://compliance-service
spring.cloud.gateway.routes[1].predicates[0]=Path=/api/v1/compliance/**

spring.cloud.gateway.routes[2].id=user-service
spring.cloud.gateway.routes[2].uri=lb://user-service
spring.cloud.gateway.routes[2].predicates[0]=Path=/api/v1/users/**
```

### Treasury Service

**File:** `treasury-service/src/main/resources/application.properties`

```properties
server.port=8081
spring.application.name=treasury-service
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/

spring.datasource.url=jdbc:postgresql://localhost:5432/vahaan_treasury
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

### Compliance Service

**File:** `compliance-service/src/main/resources/application.properties`

```properties
server.port=8082
spring.application.name=compliance-service
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

### User Service

**File:** `user-service/src/main/resources/application.properties`

```properties
server.port=8083
spring.application.name=user-service
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

## Environment-Specific Configuration

### Development Profile

Create `application-dev.properties` in each service:

```properties
# Example: treasury-service/src/main/resources/application-dev.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/vahaan_treasury_dev
logging.level.com.vahaan=DEBUG
```

Activate with: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`

### Production Profile

Create `application-prod.properties`:

```properties
spring.datasource.url=jdbc:postgresql://prod-db-host:5432/vahaan_treasury
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
logging.level.root=INFO
```

## Troubleshooting

### Common Issues

#### 1. Port Already in Use

**Error:** `Port 8080 is already in use`

**Solution:**
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -ti:8080 | xargs kill -9
```

#### 2. Database Connection Failed

**Error:** `Connection refused` or `Authentication failed`

**Solution:**
- Verify PostgreSQL is running: `pg_isready`
- Check credentials in `application.properties`
- Ensure database exists: `psql -U postgres -l`

#### 3. Service Not Registering with Eureka

**Error:** Service doesn't appear in Eureka dashboard

**Solution:**
- Verify Discovery Server is running first
- Check `eureka.client.service-url.defaultZone` in service properties
- Review service logs for connection errors

#### 4. Maven Build Failures

**Error:** Dependency download failures

**Solution:**
```bash
# Clean Maven cache
mvn clean
rm -rf ~/.m2/repository

# Rebuild
mvn clean install -U
```

#### 5. Module Not Found Errors

**Error:** `Cannot resolve symbol` in IDE

**Solution:**
```bash
# Rebuild and install common module first
cd vahaan-common
mvn clean install

# Then rebuild parent project
cd ..
mvn clean install
```

## Testing the Setup

### 1. Health Check

```bash
# Treasury Service
curl http://localhost:8081/actuator/health

# Via Gateway
curl http://localhost:8080/api/v1/treasury/calculate
```

### 2. Test Tax Calculation

```bash
curl -X POST http://localhost:8080/api/v1/treasury/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "vehicle": {
      "regNumber": "MH12AB1234",
      "vin": "VIN1234567890",
      "stateCode": "MH",
      "regDate": "2019-01-15",
      "originalInvoiceValue": 1000000.0,
      "vehicleType": "CAR"
    },
    "newStateCode": "TS",
    "preferredTaxType": "LTT"
  }'
```

### 3. Access Swagger UI

Open browser: `http://localhost:8081/swagger-ui.html`

## Docker Setup (Optional)

### Docker Compose Configuration

Create `docker-compose.yml`:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:12
    environment:
      POSTGRES_DB: vahaan_treasury
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

Run: `docker-compose up -d`

## Next Steps

1. **Seed Tax Schedules**: Populate `StateTaxSchedule` table with state-specific rates
2. **Configure Vahan Integration**: Update `VahanIntegrationService` with actual API endpoints
3. **Set Up Monitoring**: Configure logging and monitoring tools
4. **Security**: Implement authentication and authorization
5. **Testing**: Write unit and integration tests

## Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [Maven Documentation](https://maven.apache.org/guides/)

