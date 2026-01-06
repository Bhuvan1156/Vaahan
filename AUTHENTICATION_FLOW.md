# Authentication and Vehicle Selection Flow

## Overview

This document describes the complete user authentication and vehicle selection flow for inter-state vehicle transfer.

## Flow Diagram

```
1. User Login
   ├── User enters Aadhaar number
   ├── System verifies Aadhaar and fetches linked mobile number
   ├── OTP sent to mobile number
   └── User enters OTP
   
2. Authentication
   ├── OTP verified
   ├── User created/retrieved from database
   └── JWT token generated and returned
   
3. Vehicle Selection
   ├── Fetch all vehicles registered under user's Aadhaar
   ├── User selects vehicle to transfer
   ├── User selects target state
   └── Backend process initiated
```

## API Endpoints

### 1. Send OTP

**Endpoint:** `POST /api/v1/users/auth/send-otp`

**Request:**
```json
{
  "aadhaarNumber": "123456789012"
}
```

**Response:**
```json
{
  "message": "OTP sent successfully to your registered mobile number",
  "mobileNumber": "******3210",
  "otpExpirySeconds": 300
}
```

### 2. Verify OTP and Login

**Endpoint:** `POST /api/v1/users/auth/verify-otp`

**Request:**
```json
{
  "aadhaarNumber": "123456789012",
  "otp": "123456"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "message": "Login successful",
  "userInfo": {
    "aadhaarNumber": "****9012",
    "mobileNumber": "******3210",
    "fullName": "John Doe"
  }
}
```

### 3. Get User Vehicles

**Endpoint:** `GET /api/v1/users/vehicles`

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Response:**
```json
[
  {
    "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
    "regNumber": "MH12AB1234",
    "vin": "VIN12345678901234",
    "stateCode": "MH",
    "regDate": "2019-01-15",
    "vehicleType": "CAR",
    "make": "Maruti",
    "model": "Swift",
    "ownerName": "John Doe"
  }
]
```

### 4. Select Vehicle for Transfer

**Endpoint:** `POST /api/v1/users/vehicles/select`

**Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Request:**
```json
{
  "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
  "targetStateCode": "TS"
}
```

**Response:**
```json
{
  "vehicleId": "550e8400-e29b-41d4-a716-446655440000",
  "regNumber": "MH12AB1234",
  "vin": "VIN12345678901234",
  "stateCode": "MH",
  "regDate": "2019-01-15",
  "vehicleType": "CAR",
  "make": "Maruti",
  "model": "Swift",
  "ownerName": "John Doe"
}
```

## Database Schema

### Users Table
- `id` (UUID) - Primary Key
- `aadhaar_number` (VARCHAR 12) - Unique
- `mobile_number` (VARCHAR 10)
- `full_name` (VARCHAR)
- `date_of_birth` (VARCHAR)
- `address` (TEXT)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

### User Vehicles Table
- `id` (UUID) - Primary Key
- `user_id` (UUID) - Foreign Key to Users
- `vehicle_reg_number` (VARCHAR) - Unique per user
- `vin` (VARCHAR)
- `state_code` (VARCHAR 2)
- `reg_date` (TIMESTAMP)
- `vehicle_type` (VARCHAR)
- `make` (VARCHAR)
- `model` (VARCHAR)
- `owner_name` (VARCHAR)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

### OTP Sessions Table
- `id` (UUID) - Primary Key
- `aadhaar_number` (VARCHAR 12)
- `otp` (VARCHAR 6)
- `mobile_number` (VARCHAR 10)
- `expires_at` (TIMESTAMP)
- `is_verified` (BOOLEAN)
- `created_at` (TIMESTAMP)

## Configuration

### Application Properties

**Database:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/vahaan_user
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**JWT:**
```properties
jwt.secret=your-secret-key-change-this-in-production-minimum-256-bits
jwt.expiration=86400000
```

**OTP:**
```properties
otp.expiry.seconds=300
otp.length=6
```

## Integration Points

### 1. Aadhaar Verification
Currently implemented as a mock service. In production, integrate with:
- UIDAI API
- Aadhaar verification service provider
- Government database

**File:** `AadhaarVerificationService.java`

### 2. SMS/OTP Service
Currently logs OTP to console. In production, integrate with:
- Twilio
- AWS SNS
- MessageBird
- Other SMS gateway providers

**File:** `OtpService.java`

### 3. Vahan API Integration
Currently fetches from database. In production, integrate with:
- Compliance Service (which connects to Vahan API)
- Direct Vahan API calls
- Government vehicle database

**File:** `VehicleService.java`

## Security Considerations

1. **JWT Tokens:**
   - Tokens expire after 24 hours (configurable)
   - Secret key should be strong (minimum 256 bits)
   - Tokens contain user ID and Aadhaar number

2. **OTP Security:**
   - OTP expires after 5 minutes
   - OTP can only be used once
   - Failed attempts should be rate-limited (to be implemented)

3. **Data Privacy:**
   - Aadhaar numbers are masked in responses
   - Mobile numbers are masked in responses
   - Sensitive data is encrypted at rest

## Next Steps

1. **Implement Rate Limiting:**
   - Limit OTP requests per Aadhaar number
   - Limit login attempts

2. **Add Vehicle Sync:**
   - Periodic sync with Vahan API
   - Real-time vehicle data fetching

3. **Add Session Management:**
   - Token refresh mechanism
   - Logout endpoint

4. **Add Audit Logging:**
   - Log all authentication attempts
   - Log vehicle selections
   - Track transfer process

5. **Production Integrations:**
   - UIDAI API integration
   - SMS gateway integration
   - Vahan API integration

## Testing

### Test Flow

1. **Send OTP:**
```bash
curl -X POST http://localhost:8080/api/v1/users/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"aadhaarNumber": "123456789012"}'
```

2. **Verify OTP (use OTP from logs):**
```bash
curl -X POST http://localhost:8080/api/v1/users/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"aadhaarNumber": "123456789012", "otp": "123456"}'
```

3. **Get Vehicles:**
```bash
curl -X GET http://localhost:8080/api/v1/users/vehicles \
  -H "Authorization: Bearer <TOKEN_FROM_STEP_2>"
```

4. **Select Vehicle:**
```bash
curl -X POST http://localhost:8080/api/v1/users/vehicles/select \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"vehicleId": "<VEHICLE_ID>", "targetStateCode": "TS"}'
```

## Swagger Documentation

Access Swagger UI at: `http://localhost:8083/swagger-ui.html`

All endpoints are documented with:
- Request/response schemas
- Authentication requirements
- Example values
- Error responses

