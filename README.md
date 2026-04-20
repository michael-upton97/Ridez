# Ridez Car Rental Demo

A Spring Boot REST API for managing car reservations with time-based availability checking.

## Project Overview

This is an assessment project demonstrating a car rental management system backend. 

### Important Notes
- **No Database Connection**: This application uses in-memory data structures (HashMap, TreeMap) for data storage. All data is lost when the application restarts.
- **No UI**: This is a REST API only. There is no web interface or frontend. All interactions are via HTTP requests.
- **Assessment Scope**: This project focuses on backend API design, business logic, and service layer architecture.
- **AI Usage**: This project used AI assistance for populating java classes and documentation. It was not used for any design advice or desicions. While I am comfortable working with AI on designing a project, I felt it would have been unethical given the nature of this assessment

## Architecture

- **DemoApplication**: Spring Boot entry point and model definitions
- **CarController**: REST endpoint handler layer
- **CarService**: Business logic and reservation management
- **Car**: Data model for vehicles
- **CarType**: Enum defining vehicle types (SEDAN, SUV, VAN)

## Running the Application

### Prerequisites
- Java 21 or later
- Gradle 9.4.1+

### Start the Server

```bash
.\gradlew.bat bootRun
```

The server will start on `http://localhost:8080`

### Run Tests

```bash
.\gradlew.bat test
```

## API Endpoints

All endpoints are prefixed with `/api/cars`

### 1. Reserve a Car

**Endpoint:** `POST /api/cars/reserve/{id}`

**Description:** Reserve a specific car for a customer for a specified number of days starting from a given date. Returns a rental ID in the response.

**Parameters:**
- `id` (path): Car ID (long)
- `customerId` (query): Customer ID (long)
- `dailyRate` (query): Daily rental rate (double)
- `start` (query): Reservation start date (ISO 8601 date format: `YYYY-MM-DD`)
- `days` (query): Number of days to rent (integer)

**Response:**
- `201 CREATED`: Car reserved successfully with RentalResponse containing rentalId, carId, customerId, and message
- `404 NOT_FOUND`: Car not found or not available for requested period

**Response Body Example:**
```json
{
  "rentalId": "654321\uffff20260420",
  "carId": 1,
  "customerId": 100,
  "message": "Car reserved successfully"
}
```

**Example:**
```bash
curl -X POST "http://localhost:8080/api/cars/reserve/1?customerId=100&dailyRate=50.0&start=2026-04-20&days=5"
```

---

### 2. Search Available Cars by Type(s)

**Endpoint:** `GET /api/cars/search`

**Description:** Search for available cars by type(s) within a date range. If `types` is omitted, returns all available cars.

**Parameters:**
- `types` (query, optional): Comma-separated car types (SEDAN, SUV, VAN). If omitted, searches all types.
- `start` (query): Search start date (ISO 8601 date format: `YYYY-MM-DD`)
- `days` (query): Number of days for the search range (integer)

**Response:**
- `200 OK`: List of available cars matching criteria (can be empty)
- `400 BAD_REQUEST`: Invalid parameters or malformed date

**Example - All Cars:**
```bash
curl "http://localhost:8080/api/cars/search?start=2026-04-20&days=5"
```

**Example - Specific Types (comma-separated):**
```bash
curl "http://localhost:8080/api/cars/search?types=SEDAN,SUV&start=2026-04-20&days=5"
```

**Example - Single Type:**
```bash
curl "http://localhost:8080/api/cars/search?types=SEDAN&start=2026-04-20&days=5"
```

---

### 3. Search for Any Available Car of a Type

**Endpoint:** `GET /api/cars/searchFirst/{type}`

**Description:** Get the first available car of a specific type for a given date range.

**Parameters:**
- `type` (path): Car type (SEDAN, SUV, or VAN)
- `start` (query): Search start date (ISO 8601 date format: `YYYY-MM-DD`)
- `days` (query): Number of days for the search range (integer)

**Response:**
- `200 OK`: Car object with full details
- `404 NOT_FOUND`: No available cars of that type during requested period
- `400 BAD_REQUEST`: Invalid type or malformed parameters

**Example:**
```bash
curl "http://localhost:8080/api/cars/searchFirst/VAN?start=2026-04-20&days=5"
```

---

### 4. Reserve Any Available Car of a Type

**Endpoint:** `POST /api/cars/reserve-by-type/{type}`

**Description:** Automatically find and reserve the first available car of a specific type for the given date range. Returns a rental ID in the response.

**Parameters:**
- `type` (path): Car type (SEDAN, SUV, or VAN)
- `customerId` (query): Customer ID (long)
- `dailyRate` (query): Daily rental rate (double)
- `start` (query): Reservation start date (ISO 8601 date format: `YYYY-MM-DD`)
- `days` (query): Number of days to rent (integer)

**Response:**
- `201 CREATED`: Car reserved successfully with RentalResponse containing rentalId, carId, customerId, and message
- `404 NOT_FOUND`: No available cars of that type during requested period
- `400 BAD_REQUEST`: Invalid type or malformed parameters

**Response Body Example:**
```json
{
  "rentalId": "789456\uffff20260420",
  "carId": 5,
  "customerId": 101,
  "message": "Car reserved successfully"
}
```

**Example:**
```bash
curl -X POST "http://localhost:8080/api/cars/reserve-by-type/SUV?customerId=101&dailyRate=60.0&start=2026-04-20&days=5"
```

---

## Date Format

All dates use ISO 8601 date format: `YYYY-MM-DD`

**Format Components:**
- `YYYY`: 4-digit year (e.g., 2026)
- `MM`: 2-digit month (01-12)
- `DD`: 2-digit day (01-31)

**Example Values:**
- `2026-04-20` → April 20, 2026
- `2026-04-25` → April 25, 2026
- `2026-05-01` → May 1, 2026

---

## Sample Car Data

The application initializes with 12 sample cars (4 of each type):

| ID | Type  | Make      | Model       | Year |
|----|-------|-----------|-------------|------|
| 1  | SEDAN | Toyota    | Camry       | 2020 |
| 4  | SEDAN | Honda     | Accord      | 2021 |
| 7  | SEDAN | BMW       | 3 Series    | 2022 |
| 10 | SEDAN | Nissan    | Altima      | 2020 |
| 2  | SUV   | Ford      | Explorer    | 2021 |
| 5  | SUV   | Chevrolet | Tahoe       | 2020 |
| 8  | SUV   | Toyota    | 4Runner     | 2022 |
| 11 | SUV   | Jeep      | Cherokee    | 2021 |
| 3  | VAN   | Honda     | Odyssey     | 2019 |
| 6  | VAN   | Chrysler  | Pacifica    | 2021 |
| 9  | VAN   | Toyota    | Sienna      | 2020 |
| 12 | VAN   | Kia       | Carnival    | 2022 |

---

## Key Features

### Reservation Buffer
The system automatically enforces a 2-hour buffer before and after each reservation. When checking availability:
- Requested time: 10:00 AM - 6:00 PM
- Effective blocked time: 8:00 AM - 8:00 PM (includes 2-hour buffer on each end)

This prevents back-to-back bookings without adequate turnaround time.

### Thread Safety
All operations against the inventory use synchronized blocks to ensure thread-safe concurrent access.

### In-Memory Calendar
Reservations are tracked in a TreeMap keyed by LocalDate for efficient range queries.

---

## Testing

Unit tests are included for:
- **CarTests**: Model validation
- **CarServiceTests**: Business logic and reservation logic
- **CarControllerTests**: HTTP endpoint integration

Run all tests with:
```bash
.\gradlew.bat test
```

---

## Limitations & Future Enhancements

### Current Limitations
- Data is not persisted (in-memory only)
- No user authentication/authorization
- No payment processing
- No email notifications
- No UI/dashboard

### Potential Enhancements
- Integrate a relational database (PostgreSQL/MySQL)
- Add Spring Security for authentication
- Payment gateway integration
- Email/SMS notifications
- REST API documentation (Swagger/OpenAPI)
- Frontend React/Angular application
- Customer management endpoints
- Vehicle maintenance scheduling
- Rate management and pricing tiers
