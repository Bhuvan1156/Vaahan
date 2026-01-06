# API Documentation

## Treasury Service APIs

Base URL: `http://localhost:8080/api/v1/treasury` (via Gateway)  
Direct URL: `http://localhost:8081/api/v1/treasury`

### 1. Calculate Net Tax

Calculates the net tax payable when transferring a vehicle from one state to another.

**Endpoint:** `POST /calculate`

**Request Body:**
```json
{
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
}
```

**Response:**
```json
{
  "regNumber": "MH12AB1234",
  "taxDue": 120000.0,
  "refundOld": 80000.0,
  "netTax": 40000.0,
  "inconvenienceFee": 0.0,
  "taxType": "LTT",
  "status": "CALCULATED"
}
```

**Tax Type Options:**
- `LTT` - Lifetime Tax (one-time payment)
- `SUBSCRIPTION_6M` - 6-month subscription plan
- `SUBSCRIPTION_1Y` - 1-year subscription plan
- `SUBSCRIPTION_5Y` - 5-year subscription plan

**Calculation Formula:**
```
netTax = taxDue(new state) - refund(old state)
```

Where:
- `taxDue` = Original Invoice Value × New State LTT Percentage
- `refundOld` = Original LTT × (1 - Depreciation Rate × Age in Years)

### 2. Convert to Subscription

Converts an existing Lifetime Tax (LTT) payment to a subscription-based model.

**Endpoint:** `POST /convert-to-subscription`

**Request Body:**
```json
{
  "regNumber": "MH12AB1234",
  "newTaxPlan": "SUBSCRIPTION_1Y"
}
```

**Response:**
```json
{
  "regNumber": "MH12AB1234",
  "taxDue": null,
  "refundOld": null,
  "netTax": null,
  "inconvenienceFee": 750.0,
  "taxType": "SUBSCRIPTION_1Y",
  "status": "CONVERTED"
}
```

**Subscription Plans:**
- `SUBSCRIPTION_6M`: 5% of full LTT amount
- `SUBSCRIPTION_1Y`: 9% of full LTT amount
- `SUBSCRIPTION_5Y`: 40% of full LTT amount

**Note:** An inconvenience fee of ₹750 is charged for switching from LTT to subscription.

## Compliance Service APIs

Base URL: `http://localhost:8080/api/v1/compliance` (via Gateway)  
Direct URL: `http://localhost:8082/api/v1/compliance`

### 1. Get Vehicle Details

Fetches vehicle information from Vahan database.

**Endpoint:** `GET /vehicle/{regNumber}`

**Path Parameters:**
- `regNumber` (string): Vehicle registration number

**Response:**
```json
{
  "regNumber": "MH12AB1234",
  "vin": "VIN1234567890",
  "stateCode": "MH",
  "regDate": "2019-01-15",
  "originalInvoiceValue": 1000000.0,
  "vehicleType": "CAR"
}
```

### 2. Initiate Transfer

Initiates the inter-state vehicle transfer process.

**Endpoint:** `POST /transfer/initiate`

**Query Parameters:**
- `regNumber` (string): Vehicle registration number
- `targetState` (string): Target state code (e.g., "TS")

**Response:**
```
Transfer initiated for MH12AB1234 to TS. Current Status: NOC_APPLIED
```

**Transfer Lifecycle States:**
1. `NOC_APPLIED` - NOC application submitted
2. `VERIFIED` - Documents verified
3. `TAX_CALCULATED` - Tax amount calculated
4. `PAID` - Tax payment completed
5. `RE_REGISTRATION` - Re-registration in new state

## User Service APIs

Base URL: `http://localhost:8080/api/v1/users` (via Gateway)  
Direct URL: `http://localhost:8083/api/v1/users`

### 1. Generate Form 16

Generates RTO Form 16 PDF with pre-filled vehicle and owner information.

**Endpoint:** `POST /documents/form16`

**Request Body:**
```json
{
  "regNumber": "MH12AB1234",
  "vin": "VIN1234567890",
  "stateCode": "MH",
  "regDate": "2019-01-15",
  "originalInvoiceValue": 1000000.0,
  "vehicleType": "CAR"
}
```

**Query Parameters:**
- `ownerName` (string): Vehicle owner's full name

**Response:**
- Content-Type: `application/pdf`
- Returns PDF file download

## Error Responses

All endpoints may return the following error responses:

**400 Bad Request:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request parameters"
}
```

**404 Not Found:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Tax schedule not found for new state"
}
```

**500 Internal Server Error:**
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

## OpenAPI/Swagger Documentation

Access interactive API documentation:
- Treasury Service: `http://localhost:8081/swagger-ui.html`
- API Docs: `http://localhost:8081/api-docs`

