# Database Schema Documentation

## Entity Relationship Diagram

```mermaid
erDiagram
    StateTaxSchedule {
        Long id PK
        String stateCode
        String vehicleType
        Integer ageMinYear
        Integer ageMaxYear
        Double lttPercentage
        Double depreciationRate
    }
    
    Vehicle {
        UUID id PK
        String regNumber UK
        String vin
        String stateCode
        LocalDate regDate
        Double originalInvoiceValue
    }
    
    TaxTransaction {
        UUID id PK
        String regNumber
        Double taxDue
        Double refundOld
        Double netTax
        Double inconvenienceFee
        String taxType
        String status
        LocalDateTime transactionDate
    }
    
    Vehicle ||--o{ TaxTransaction : "has"
```

## Entity Details

### StateTaxSchedule

Stores tax rates and depreciation schedules for different states, vehicle types, and age ranges.

**Table:** `state_tax_schedule`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| `state_code` | VARCHAR(2) | NOT NULL | State code (e.g., "MH", "TS") |
| `vehicle_type` | VARCHAR(50) | NOT NULL | Vehicle type (e.g., "CAR", "TWO_WHEELER") |
| `age_min_year` | INTEGER | NOT NULL | Minimum age in years for this schedule |
| `age_max_year` | INTEGER | NOT NULL | Maximum age in years for this schedule |
| `ltt_percentage` | DOUBLE | NOT NULL | Lifetime Tax percentage (e.g., 12.0 for 12%) |
| `depreciation_rate` | DOUBLE | NOT NULL | Annual depreciation rate percentage |

**Indexes:**
- Composite index on `(state_code, vehicle_type, age_min_year, age_max_year)`

**Sample Data:**
```sql
INSERT INTO state_tax_schedule (state_code, vehicle_type, age_min_year, age_max_year, ltt_percentage, depreciation_rate)
VALUES 
  ('MH', 'CAR', 0, 5, 12.0, 10.0),
  ('MH', 'CAR', 6, 10, 12.0, 15.0),
  ('TS', 'CAR', 0, 5, 10.0, 8.0),
  ('TS', 'CAR', 6, 10, 10.0, 12.0);
```

### Vehicle

Stores vehicle registration and invoice information.

**Table:** `vehicle`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `reg_number` | VARCHAR(20) | UNIQUE, NOT NULL | Vehicle registration number |
| `vin` | VARCHAR(50) | NOT NULL | Vehicle Identification Number |
| `state_code` | VARCHAR(2) | NOT NULL | Current registration state |
| `reg_date` | DATE | NOT NULL | Original registration date |
| `original_invoice_value` | DOUBLE | NOT NULL | Original invoice value at purchase |

**Indexes:**
- Unique index on `reg_number`
- Index on `state_code` for filtering

**Sample Data:**
```sql
INSERT INTO vehicle (id, reg_number, vin, state_code, reg_date, original_invoice_value)
VALUES 
  (gen_random_uuid(), 'MH12AB1234', 'VIN1234567890', 'MH', '2019-01-15', 1000000.0);
```

### TaxTransaction

Records all tax calculations, payments, and subscription conversions.

**Table:** `tax_transaction`

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `reg_number` | VARCHAR(20) | NOT NULL | Vehicle registration number |
| `tax_due` | DOUBLE | NULL | Tax amount due in new state |
| `refund_old` | DOUBLE | NULL | Refund amount from old state |
| `net_tax` | DOUBLE | NULL | Net tax payable (taxDue - refundOld) |
| `inconvenience_fee` | DOUBLE | DEFAULT 0.0 | Fee for subscription conversion |
| `tax_type` | VARCHAR(50) | NOT NULL | Tax type (LTT, SUBSCRIPTION_6M, etc.) |
| `status` | VARCHAR(50) | NOT NULL | Transaction status |
| `transaction_date` | TIMESTAMP | NOT NULL | Transaction timestamp |

**Indexes:**
- Index on `reg_number` for vehicle history lookup
- Index on `transaction_date` for time-based queries
- Index on `status` for filtering

**Status Values:**
- `CALCULATED` - Tax amount calculated
- `CONVERTED` - Converted to subscription
- `PAID` - Payment completed
- `REFUNDED` - Refund processed

**Sample Data:**
```sql
INSERT INTO tax_transaction (id, reg_number, tax_due, refund_old, net_tax, inconvenience_fee, tax_type, status, transaction_date)
VALUES 
  (gen_random_uuid(), 'MH12AB1234', 120000.0, 80000.0, 40000.0, 0.0, 'LTT', 'CALCULATED', NOW());
```

## Relationships

### Vehicle ↔ TaxTransaction
- **Relationship:** One-to-Many
- **Description:** A vehicle can have multiple tax transactions (calculations, conversions, payments)
- **Foreign Key:** `tax_transaction.reg_number` references `vehicle.reg_number`

## Tax Calculation Logic

### Net Tax Formula

```
netTax = taxDue(new state) - refund(old state)
```

### Tax Due Calculation

```
taxDue = originalInvoiceValue × (newStateLTTPercentage / 100)
```

### Refund Calculation

```
originalLTT = originalInvoiceValue × (oldStateLTTPercentage / 100)
refundOld = originalLTT × (1 - (depreciationRate × ageInYears / 100))
if refundOld < 0: refundOld = 0
```

### Subscription Tax Calculation

Based on the selected plan:
- `SUBSCRIPTION_6M`: `netTax × 0.05` (5% of LTT)
- `SUBSCRIPTION_1Y`: `netTax × 0.09` (9% of LTT)
- `SUBSCRIPTION_5Y`: `netTax × 0.40` (40% of LTT)

## Database Initialization

### Schema Creation

The application uses JPA/Hibernate with `spring.jpa.hibernate.ddl-auto=update`, which automatically creates/updates tables on startup.

### Manual Schema (Optional)

If you prefer manual schema creation:

```sql
CREATE TABLE state_tax_schedule (
    id BIGSERIAL PRIMARY KEY,
    state_code VARCHAR(2) NOT NULL,
    vehicle_type VARCHAR(50) NOT NULL,
    age_min_year INTEGER NOT NULL,
    age_max_year INTEGER NOT NULL,
    ltt_percentage DOUBLE PRECISION NOT NULL,
    depreciation_rate DOUBLE PRECISION NOT NULL
);

CREATE TABLE vehicle (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reg_number VARCHAR(20) UNIQUE NOT NULL,
    vin VARCHAR(50) NOT NULL,
    state_code VARCHAR(2) NOT NULL,
    reg_date DATE NOT NULL,
    original_invoice_value DOUBLE PRECISION NOT NULL
);

CREATE TABLE tax_transaction (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reg_number VARCHAR(20) NOT NULL,
    tax_due DOUBLE PRECISION,
    refund_old DOUBLE PRECISION,
    net_tax DOUBLE PRECISION,
    inconvenience_fee DOUBLE PRECISION DEFAULT 0.0,
    tax_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    transaction_date TIMESTAMP NOT NULL
);

CREATE INDEX idx_tax_schedule_lookup ON state_tax_schedule(state_code, vehicle_type, age_min_year, age_max_year);
CREATE INDEX idx_vehicle_state ON vehicle(state_code);
CREATE INDEX idx_tax_transaction_reg ON tax_transaction(reg_number);
CREATE INDEX idx_tax_transaction_date ON tax_transaction(transaction_date);
CREATE INDEX idx_tax_transaction_status ON tax_transaction(status);
```

## Data Migration

### Seeding Tax Schedules

A data migration script or initialization service should populate tax schedules for all supported states:

```sql
-- Maharashtra (MH) - Car
INSERT INTO state_tax_schedule VALUES 
  (1, 'MH', 'CAR', 0, 5, 12.0, 10.0),
  (2, 'MH', 'CAR', 6, 10, 12.0, 15.0),
  (3, 'MH', 'CAR', 11, 15, 12.0, 20.0);

-- Telangana (TS) - Car
INSERT INTO state_tax_schedule VALUES 
  (4, 'TS', 'CAR', 0, 5, 10.0, 8.0),
  (5, 'TS', 'CAR', 6, 10, 10.0, 12.0),
  (6, 'TS', 'CAR', 11, 15, 10.0, 18.0);
```

## Query Examples

### Find Tax Schedule for Vehicle

```sql
SELECT * FROM state_tax_schedule
WHERE state_code = 'TS'
  AND vehicle_type = 'CAR'
  AND age_min_year <= 5
  AND age_max_year >= 5;
```

### Get Vehicle Tax History

```sql
SELECT * FROM tax_transaction
WHERE reg_number = 'MH12AB1234'
ORDER BY transaction_date DESC;
```

### Calculate Average Net Tax by State

```sql
SELECT 
    v.state_code,
    AVG(tt.net_tax) as avg_net_tax,
    COUNT(*) as transaction_count
FROM tax_transaction tt
JOIN vehicle v ON tt.reg_number = v.reg_number
GROUP BY v.state_code;
```

