# Vahaan-Connect Backend

A government-compliant microservices platform designed to resolve inter-state vehicle mobility issues including NOC processing, tax refunds, and vehicle re-registration. The system bridges the gap between current manual RTO processes and a future-ready "Tax-as-a-Service" subscription model.

## 🏗️ Architecture Overview

Vahaan-Connect is built using a microservices architecture with Spring Boot 3.x, featuring:

- **Service Discovery**: Eureka Server for automatic service registration and discovery
- **API Gateway**: Spring Cloud Gateway for centralized routing and load balancing
- **Microservices**: Three core services handling treasury, compliance, and user management
- **Database**: PostgreSQL for persistent data storage
- **Integration**: RESTful APIs for Vahan/Sarathi government systems

## 📦 Project Structure

```
vahaan-connect/
├── vahaan-common/          # Shared DTOs and utilities
├── discovery-server/       # Eureka Service Discovery
├── api-gateway/            # Spring Cloud Gateway
├── treasury-service/       # Tax calculation and subscription engine
├── compliance-service/     # Government connector and state transfers
└── user-service/           # KYC and document management
```

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- IDE (IntelliJ IDEA / Eclipse / VS Code)

### Setup Instructions

1. **Clone and Build**
   ```bash
   cd vahaan-connect
   mvn clean install
   ```

2. **Database Setup**
   ```sql
   CREATE DATABASE vahaan_treasury;
   ```

3. **Start Services** (in order)
   ```bash
   # Terminal 1: Discovery Server
   cd discovery-server
   mvn spring-boot:run

   # Terminal 2: API Gateway
   cd api-gateway
   mvn spring-boot:run

   # Terminal 3: Treasury Service
   cd treasury-service
   mvn spring-boot:run

   # Terminal 4: Compliance Service
   cd compliance-service
   mvn spring-boot:run

   # Terminal 5: User Service
   cd user-service
   mvn spring-boot:run
   ```

### Service Ports

| Service | Port | Description |
|---------|------|-------------|
| Discovery Server | 8761 | Eureka Dashboard |
| API Gateway | 8080 | Centralized API Entry Point |
| Treasury Service | 8081 | Tax Calculation Engine |
| Compliance Service | 8082 | Government Integration |
| User Service | 8083 | Document Management |

## 🔑 Core Features

### 1. Treasury & Settlement Service
- **Net Tax Calculation**: Implements `netTax = taxDue(new) - refund(old)` formula
- **State Tax Schedules**: Age-based depreciation and LTT rates for different states
- **Subscription Engine**: Modular subscription plans (6M, 1Y, 5Y) as alternative to lifetime tax
- **Policy Bridge**: Seamless switching between LTT and subscription models

### 2. Compliance & State Service
- **Government Connector**: Integration with Vahan/Sarathi APIs
- **State Machine**: Tracks transfer lifecycle (NOC → Verified → Tax Calculated → Paid → Re-registration)
- **Vehicle Status**: Fetches vehicle registration status and ownership records

### 3. User & Document Management Service
- **KYC Management**: User verification and document handling
- **RTO Automation**: Auto-generates official RTO PDF forms (Form 16, Form DT, Refund Request Letter)
- **Document Pre-filling**: Automatically populates forms with user and vehicle data

## 📚 Documentation

- [API Documentation](./docs/API.md) - Detailed API endpoints and contracts
- [Architecture Guide](./docs/ARCHITECTURE.md) - System design and microservices overview
- [Database Schema](./docs/DATABASE.md) - Entity Relationship Diagram and data models
- [Setup Guide](./docs/SETUP.md) - Detailed setup and configuration instructions
- [Development Guide](./docs/DEVELOPMENT.md) - Coding standards and best practices

## 🧪 Testing

### API Testing

Access Swagger UI for Treasury Service:
```
http://localhost:8081/swagger-ui.html
```

### Sample API Calls

**Calculate Net Tax:**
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

## 🔒 Security Considerations

- All services are registered with Eureka for secure service discovery
- API Gateway provides a single entry point for external access
- Future enhancements: OAuth2/JWT authentication, role-based access control

## 🛣️ Roadmap

- [ ] Complete Vahan/Sarathi API integration
- [ ] Payment gateway integration
- [ ] Real-time status tracking via WebSocket
- [ ] Advanced subscription management dashboard
- [ ] Multi-state tax schedule expansion
- [ ] Automated NOC processing workflow

## 📄 License

This project is proprietary software for Vahaan-Connect platform.

## 👥 Contributing

For internal development guidelines, refer to the [Development Guide](./docs/DEVELOPMENT.md).

