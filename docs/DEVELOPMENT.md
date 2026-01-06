# Development Guide

## Development Workflow

### 1. Project Structure

```
vahaan-connect/
├── vahaan-common/              # Shared module - build first
│   └── src/main/java/com/vahaan/common/dto/
├── discovery-server/           # Infrastructure service
├── api-gateway/                # Infrastructure service
├── treasury-service/           # Core business logic
├── compliance-service/         # Government integration
└── user-service/               # Document management
```

### 2. Building Modules

Always build in this order:

```bash
# 1. Build common module first
cd vahaan-common
mvn clean install

# 2. Build all modules from root
cd ..
mvn clean install
```

### 3. Running Services Locally

**Option 1: Individual Terminals**
```bash
# Terminal 1
cd discovery-server && mvn spring-boot:run

# Terminal 2
cd api-gateway && mvn spring-boot:run

# Terminal 3
cd treasury-service && mvn spring-boot:run

# Terminal 4
cd compliance-service && mvn spring-boot:run

# Terminal 5
cd user-service && mvn spring-boot:run
```

**Option 2: IDE Run Configurations**
- Create run configurations for each service
- Set working directory to respective service folder
- Run all configurations in parallel

## Code Standards

### Naming Conventions

- **Packages**: `com.vahaan.<service>.<layer>` (e.g., `com.vahaan.treasury.service`)
- **Classes**: PascalCase (e.g., `TaxCalculationService`)
- **Methods**: camelCase (e.g., `calculateNetTax`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `MAX_RETRY_COUNT`)
- **DTOs**: End with `DTO` (e.g., `TaxResponseDTO`)

### Package Structure

Each service follows this structure:

```
com.vahaan.<service>/
├── <Service>Application.java    # Main class
├── controller/                   # REST controllers
├── service/                      # Business logic
├── repository/                   # Data access
├── entity/                       # JPA entities
└── dto/                          # Service-specific DTOs (if any)
```

### Code Style

- Use Lombok annotations (`@Data`, `@Builder`, `@RequiredArgsConstructor`)
- Prefer constructor injection over field injection
- Use `@Service` for business logic classes
- Use `@Repository` for data access classes
- Use `@RestController` for API endpoints

## Adding New Features

### Example: Adding a New Tax Calculation Method

1. **Add DTO** (if needed in `vahaan-common`):
```java
// vahaan-common/src/main/java/com/vahaan/common/dto/NewTaxRequestDTO.java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewTaxRequestDTO {
    private String regNumber;
    // ... other fields
}
```

2. **Add Service Method**:
```java
// treasury-service/.../service/TaxCalculationService.java
public TaxResponseDTO calculateNewTax(NewTaxRequestDTO request) {
    // Implementation
}
```

3. **Add Controller Endpoint**:
```java
// treasury-service/.../controller/TreasuryController.java
@PostMapping("/new-endpoint")
public ResponseEntity<TaxResponseDTO> newEndpoint(@RequestBody NewTaxRequestDTO request) {
    return ResponseEntity.ok(taxService.calculateNewTax(request));
}
```

4. **Update API Documentation**:
   - Update `docs/API.md` with new endpoint details

## Testing

### Unit Testing

Create test classes in `src/test/java`:

```java
@SpringBootTest
class TaxCalculationServiceTest {
    
    @Autowired
    private TaxCalculationService taxService;
    
    @Test
    void testCalculateNetTax() {
        // Test implementation
    }
}
```

### Integration Testing

Test API endpoints:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class TreasuryControllerIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testCalculateEndpoint() throws Exception {
        // Test implementation
    }
}
```

## Database Migrations

### Using JPA Auto-DDL

Current setup uses `spring.jpa.hibernate.ddl-auto=update`

**Pros:**
- Automatic schema updates
- Good for development

**Cons:**
- Not suitable for production
- No version control

### Manual Migrations (Recommended for Production)

Use Flyway or Liquibase:

1. **Add Flyway Dependency**:
```xml
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
```

2. **Create Migration Scripts**:
```
src/main/resources/db/migration/
  V1__Create_tables.sql
  V2__Add_indexes.sql
```

## Logging

### Logging Configuration

Add to `application.properties`:

```properties
logging.level.com.vahaan=DEBUG
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=DEBUG
logging.file.name=logs/vahaan-connect.log
```

### Logging Best Practices

```java
@Service
@Slf4j  // Lombok annotation
public class TaxCalculationService {
    
    public TaxResponseDTO calculateNetTax(TaxCalculationRequestDTO request) {
        log.info("Calculating net tax for vehicle: {}", request.getVehicle().getRegNumber());
        
        try {
            // Calculation logic
            log.debug("Tax calculation completed: netTax={}", netTax);
            return response;
        } catch (Exception e) {
            log.error("Error calculating tax for vehicle: {}", 
                     request.getVehicle().getRegNumber(), e);
            throw e;
        }
    }
}
```

## Error Handling

### Global Exception Handler

Create in each service:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException e) {
        ErrorResponse error = ErrorResponse.builder()
            .message(e.getMessage())
            .timestamp(LocalDateTime.now())
            .build();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

## API Versioning

Current version: `v1`

To add new version:

1. Create new controller:
```java
@RestController
@RequestMapping("/api/v2/treasury")
public class TreasuryControllerV2 {
    // New endpoints
}
```

2. Update Gateway routes:
```properties
spring.cloud.gateway.routes[3].id=treasury-service-v2
spring.cloud.gateway.routes[3].uri=lb://treasury-service
spring.cloud.gateway.routes[3].predicates[0]=Path=/api/v2/treasury/**
```

## Performance Optimization

### Database Query Optimization

1. **Use Indexes**: Ensure proper indexes on frequently queried columns
2. **Pagination**: Implement pagination for list endpoints
3. **Caching**: Cache tax schedules in Redis

### Service Optimization

1. **Async Processing**: Use `@Async` for long-running tasks
2. **Connection Pooling**: Configure HikariCP properly
3. **Response Compression**: Enable gzip compression

## Security Best Practices

### Current State
- No authentication/authorization (development only)

### Production Requirements

1. **Add Spring Security**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

2. **JWT Authentication**:
   - Generate tokens on login
   - Validate tokens on each request
   - Role-based access control

3. **API Rate Limiting**:
   - Prevent abuse
   - Use Spring Cloud Gateway filters

## Git Workflow

### Branch Strategy

- `main`: Production-ready code
- `develop`: Integration branch
- `feature/*`: New features
- `bugfix/*`: Bug fixes
- `hotfix/*`: Critical production fixes

### Commit Messages

Format: `[SERVICE] TYPE: Description`

Examples:
- `[TREASURY] FEAT: Add subscription conversion endpoint`
- `[COMPLIANCE] FIX: Correct Vahan API integration`
- `[COMMON] REFACTOR: Update VehicleDTO structure`

## Code Review Checklist

- [ ] Code follows naming conventions
- [ ] Proper error handling
- [ ] Logging added for important operations
- [ ] Unit tests written
- [ ] API documentation updated
- [ ] No hardcoded values (use properties)
- [ ] Database queries optimized
- [ ] Security considerations addressed

## Debugging Tips

### Enable Debug Logging

```properties
logging.level.com.vahaan.treasury=DEBUG
logging.level.org.springframework.web=DEBUG
```

### Remote Debugging

Add JVM arguments:
```
-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005
```

Connect IDE debugger to port 5005.

### Database Query Logging

```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

## Common Tasks

### Adding a New State Tax Schedule

```java
StateTaxSchedule schedule = StateTaxSchedule.builder()
    .stateCode("KA")
    .vehicleType("CAR")
    .ageMinYear(0)
    .ageMaxYear(5)
    .lttPercentage(11.0)
    .depreciationRate(9.0)
    .build();
scheduleRepository.save(schedule);
```

### Generating Test Data

Create a `@Component` class with `@PostConstruct`:

```java
@Component
@RequiredArgsConstructor
public class DataInitializer {
    private final StateTaxScheduleRepository scheduleRepository;
    
    @PostConstruct
    public void init() {
        // Initialize test data
    }
}
```

## Resources

- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Lombok Documentation](https://projectlombok.org/features/all)
- [PostgreSQL Best Practices](https://wiki.postgresql.org/wiki/Don%27t_Do_This)

