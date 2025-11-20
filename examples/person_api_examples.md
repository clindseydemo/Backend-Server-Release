# Person API Examples

This document provides examples of how to use the Person API for testing PII (Personally Identifiable Information) data.

## Starting the Server

```bash
# Using sbt run
sbt "runMain com.yotpo.metorikku.api.PersonApiMain"

# Or with custom port
sbt "runMain com.yotpo.metorikku.api.PersonApiMain 9000"
```

The server will start on port 8080 by default (or the port you specify).

## API Endpoints

Base URL: `http://localhost:8080/api/persons`

### 1. Create a Person (POST)

```bash
curl -X POST http://localhost:8080/api/persons \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "555-1234",
    "ssn": "123-45-6789",
    "dateOfBirth": "1990-01-15",
    "address": {
      "street": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "country": "USA"
    },
    "creditCardNumber": "4532-1234-5678-9010",
    "passportNumber": "A12345678",
    "driverLicenseNumber": "DL123456789"
  }'
```

### 2. Get All Persons (GET)

```bash
curl http://localhost:8080/api/persons
```

### 3. Get Person by ID (GET)

```bash
curl http://localhost:8080/api/persons/1
```

### 4. Update a Person (PUT)

```bash
curl -X PUT http://localhost:8080/api/persons/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane.doe@example.com",
    "phoneNumber": "555-5678",
    "ssn": "987-65-4321",
    "dateOfBirth": "1992-05-20",
    "address": {
      "street": "456 Oak Ave",
      "city": "Los Angeles",
      "state": "CA",
      "zipCode": "90001",
      "country": "USA"
    }
  }'
```

### 5. Delete a Person (DELETE)

```bash
curl -X DELETE http://localhost:8080/api/persons/1
```

## Example Person JSON Structure

```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "555-1234",
  "ssn": "123-45-6789",
  "dateOfBirth": "1990-01-15",
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "creditCardNumber": "4532-1234-5678-9010",
  "passportNumber": "A12345678",
  "driverLicenseNumber": "DL123456789"
}
```

## PII Fields

The Person model includes the following PII fields for testing:

- **Basic PII:**
  - `firstName` - First name
  - `lastName` - Last name
  - `email` - Email address
  - `phoneNumber` - Phone number
  - `address` - Full address (street, city, state, zipCode, country)

- **Sensitive PII:**
  - `ssn` - Social Security Number
  - `dateOfBirth` - Date of birth
  - `creditCardNumber` - Credit card number (optional)
  - `passportNumber` - Passport number (optional)
  - `driverLicenseNumber` - Driver's license number (optional)

## Testing Notes

- All data is stored in-memory and will be lost when the server stops
- The server is thread-safe and can handle concurrent requests
- No authentication or authorization is implemented (for testing purposes)
- All endpoints return JSON responses
- CORS is enabled for all origins (for testing purposes)

## Error Responses

The API returns standard HTTP status codes:

- `200 OK` - Successful GET, PUT, DELETE
- `201 Created` - Successful POST
- `400 Bad Request` - Invalid JSON or validation error
- `404 Not Found` - Person not found
- `500 Internal Server Error` - Server error

Example error response:
```json
{
  "error": "Person with id 999 not found"
}
```

