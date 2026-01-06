# Architecture Documentation

## System Architecture

Vahaan-Connect follows a microservices architecture pattern with service discovery and API gateway for centralized routing.

```mermaid
graph TB
    Client[Client Applications] --> Gateway[API Gateway :8080]
    Gateway --> Discovery[Eureka Discovery :8761]
    Gateway --> Treasury[Treasury Service :8081]
    Gateway --> Compliance[Compliance Service :8082]
    Gateway --> User[User Service :8083]
    Treasury --> DB[(PostgreSQL)]
    Treasury --> Discovery
    Compliance --> Discovery
    User --> Discovery
    Compliance -.-> Vahan[Vahan/Sarathi APIs]
```

## Microservices Overview

### 1. Discovery Server (Eureka)

**Purpose:** Service registration and discovery

**Technology:**
- Spring Cloud Netflix Eureka Server
- Port: 8761

**Responsibilities:**
- Registers all microservices
- Provides service discovery for inter-service communication
- Health monitoring of registered services

**Configuration:**
- Standalone mode (does not register itself)
- Dashboard available at `http://localhost:8761`

### 2. API Gateway

**Purpose:** Centralized entry point for all client requests

**Technology:**
- Spring Cloud Gateway
- Port: 8080

**Responsibilities:**
- Routes requests to appropriate microservices
- Load balancing across service instances
- Single point of entry for external clients

**Routes:**
- `/api/v1/treasury/**` → Treasury Service
- `/api/v1/compliance/**` → Compliance Service
- `/api/v1/users/**` → User Service

### 3. Treasury Service

**Purpose:** Core tax calculation and subscription management

**Technology:**
- Spring Boot 3.x
- Spring Data JPA / Hibernate
- PostgreSQL
- Port: 8081

**Key Components:**

#### Entities
- `StateTaxSchedule`: Stores LTT rates and depreciation by state, vehicle type, and age
- `Vehicle`: Vehicle registration and invoice information
- `TaxTransaction`: Records all tax calculations and payments

#### Services
- `TaxCalculationService`: Implements net tax calculation logic
  - Formula: `netTax = taxDue(new) - refund(old)`
  - Handles subscription plan calculations
  - Policy bridge for tax type switching

#### Repositories
- `StateTaxScheduleRepository`: Tax schedule lookups
- `VehicleRepository`: Vehicle data access
- `TaxTransactionRepository`: Transaction history

### 4. Compliance Service

**Purpose:** Government system integration and transfer lifecycle management

**Technology:**
- Spring Boot 3.x
- Port: 8082

**Key Components:**

#### Services
- `VahanIntegrationService`: Interfaces with Vahan/Sarathi APIs
  - Fetches vehicle registration status
  - Retrieves ownership records
  - Gets original tax payment history

#### State Machine
Tracks transfer lifecycle:
```
NOC_APPLIED → VERIFIED → TAX_CALCULATED → PAID → RE_REGISTRATION
```

### 5. User Service

**Purpose:** User management and document generation

**Technology:**
- Spring Boot 3.x
- iText 7 (PDF generation)
- Port: 8083

**Key Components:**

#### Services
- `DocumentService`: Generates RTO forms
  - Form 16 (Transfer Certificate)
  - Form DT (Duplicate Registration)
  - Refund Request Letter

**Features:**
- Auto-fills forms with vehicle and owner data
- Generates official PDF documents
- KYC document management

## Shared Components

### vahaan-common Module

**Purpose:** Shared DTOs and utilities across all services

**DTOs:**
- `VehicleDTO`: Vehicle information transfer object
- `TaxCalculationRequestDTO`: Tax calculation input
- `TaxResponseDTO`: Tax calculation result
- `SubscriptionSwitchRequestDTO`: Subscription conversion request

## Data Flow

### Tax Calculation Flow

```mermaid
sequenceDiagram
    participant Client
    participant Gateway
    participant Treasury
    participant Compliance
    participant DB

    Client->>Gateway: POST /api/v1/treasury/calculate
    Gateway->>Treasury: Forward request
    Treasury->>Compliance: Fetch vehicle details (optional)
    Compliance-->>Treasury: Vehicle data
    Treasury->>DB: Query tax schedules
    DB-->>Treasury: State tax rates
    Treasury->>Treasury: Calculate netTax
    Treasury->>DB: Save transaction
    Treasury-->>Gateway: TaxResponseDTO
    Gateway-->>Client: Response
```

### Subscription Conversion Flow

```mermaid
sequenceDiagram
    participant Client
    participant Gateway
    participant Treasury
    participant DB

    Client->>Gateway: POST /api/v1/treasury/convert-to-subscription
    Gateway->>Treasury: Forward request
    Treasury->>DB: Fetch existing transaction
    DB-->>Treasury: Previous tax record
    Treasury->>Treasury: Apply inconvenience fee
    Treasury->>Treasury: Calculate subscription amount
    Treasury->>DB: Save conversion transaction
    Treasury-->>Gateway: TaxResponseDTO
    Gateway-->>Client: Response
```

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Spring Boot | 3.2.0 |
| Cloud | Spring Cloud | 2023.0.0 |
| Service Discovery | Netflix Eureka | Latest |
| API Gateway | Spring Cloud Gateway | Latest |
| Database | PostgreSQL | 12+ |
| ORM | Spring Data JPA / Hibernate | Latest |
| PDF Generation | iText 7 | 8.0.2 |
| Build Tool | Maven | 3.6+ |
| Java Version | Java | 17 |

## Communication Patterns

### Synchronous Communication
- REST APIs for all inter-service communication
- API Gateway routes requests to appropriate services
- Service discovery via Eureka for dynamic routing

### Future Enhancements
- Message queues (RabbitMQ/Kafka) for async processing
- Event-driven architecture for state changes
- WebSocket for real-time status updates

## Security Architecture

### Current State
- Service-to-service communication via Eureka
- Centralized API access through Gateway

### Planned Enhancements
- OAuth2/JWT authentication
- Role-based access control (RBAC)
- API rate limiting
- Service mesh (Istio) for advanced security

## Scalability Considerations

- **Horizontal Scaling**: All services are stateless and can be scaled independently
- **Load Balancing**: API Gateway distributes load across service instances
- **Database**: PostgreSQL can be configured for read replicas
- **Caching**: Future implementation of Redis for frequently accessed tax schedules

## Deployment Architecture

### Development
- All services run locally
- Single PostgreSQL instance
- Eureka for service discovery

### Production (Recommended)
- Containerized services (Docker/Kubernetes)
- Separate database instances per service (or shared with proper isolation)
- Load balancers for high availability
- Monitoring and logging (ELK stack, Prometheus)

