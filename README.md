# Fenix Multi-tenant Commerce Platform

A Java-based backend system supporting multiple organizations, where each organization can operate multiple eCommerce websites. The platform handles order, fulfillment, and tracking information with multi-tenant data isolation.

## Technology Stack

- **Java 17+**
- **Spring Boot 3.2.x**
- **Spring Data JPA**
- **MySQL 8.0+**
- **MapStruct** - DTO mapping
- **Lombok** - Boilerplate reduction
- **SpringDoc OpenAPI** - API documentation
- **Maven** - Build tool

## Architecture

The application follows a layered architecture with clean separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                     REST Controllers                         │
│  (OrganizationController, WebsiteController, OrderController,│
│   FulfillmentController, TrackingController)                 │
├─────────────────────────────────────────────────────────────┤
│                      Service Layer                           │
│  (Business logic, validation, transaction management)        │
├─────────────────────────────────────────────────────────────┤
│                    Repository Layer                          │
│  (Spring Data JPA repositories)                              │
├─────────────────────────────────────────────────────────────┤
│                     Entity Layer                             │
│  (JPA entities mapped to database tables)                    │
├─────────────────────────────────────────────────────────────┤
│                       MySQL 8.0                              │
└─────────────────────────────────────────────────────────────┘
```

## Entity Relationships

```
Organization (Tenant)
    │
    └── 1:N ── Website (Store)
                   │
                   └── 1:N ── Order
                                 │
                                 └── 1:N ── Fulfillment
                                               │
                                               └── 1:N ── Tracking
                                                             │
                                                             └── 1:N ── TrackingEvent
```

## Project Structure

```
src/main/java/com/fenix/platform/
├── FenixPlatformApplication.java      # Main application entry point
├── config/                            # Configuration classes
│   ├── JpaConfig.java
│   └── OpenApiConfig.java
├── controller/                        # REST API controllers
│   ├── OrganizationController.java
│   ├── WebsiteController.java
│   ├── OrderController.java
│   ├── FulfillmentController.java
│   └── TrackingController.java
├── dto/                               # Data Transfer Objects
│   ├── request/                       # Request DTOs
│   └── response/                      # Response DTOs
├── entity/                            # JPA entities
│   ├── Tenant.java
│   ├── Store.java
│   ├── Order.java
│   ├── OrderItem.java
│   ├── Fulfillment.java
│   ├── Tracking.java
│   └── TrackingEvent.java
├── enums/                             # Enumeration types
├── exception/                         # Custom exceptions & handlers
│   ├── ResourceNotFoundException.java
│   ├── DuplicateResourceException.java
│   ├── BadRequestException.java
│   └── GlobalExceptionHandler.java
├── mapper/                            # MapStruct mappers
├── repository/                        # Spring Data repositories
└── service/                           # Business logic services
    └── impl/                          # Service implementations
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+

### Database Setup

1. Create the database:
```sql
CREATE DATABASE logistics_platform
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

2. Run the schema script:
```bash
mysql -u root -p logistics_platform < fenix_test_db.sql
```

### Configuration

Update `application.yml` with your database credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/logistics_platform
    username: your_username
    password: your_password
```

Or use environment variables:
```bash
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

### Build & Run

```bash
# Build the project
mvn clean package

# Run the application
mvn spring-boot:run

# Or run the JAR directly
java -jar target/fenix-platform-1.0.0-SNAPSHOT.jar
```

## API Endpoints

The API is available at `http://localhost:8080/api`

### Organizations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /organizations | Create organization |
| GET | /organizations | List organizations |
| GET | /organizations/search | Search by external ID |
| GET | /organizations/{id} | Get by ID |
| PUT | /organizations/{id} | Full update |
| PATCH | /organizations/{id} | Partial update |
| DELETE | /organizations/{id} | Delete |

### Websites
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /organizations/{orgId}/websites | Create website |
| GET | /organizations/{orgId}/websites | List websites |
| GET | /organizations/{orgId}/websites/search | Search websites |
| GET | /organizations/{orgId}/websites/{id} | Get by ID |
| PUT | /organizations/{orgId}/websites/{id} | Full update |
| PATCH | /organizations/{orgId}/websites/{id} | Partial update |
| DELETE | /organizations/{orgId}/websites/{id} | Delete |

### Orders
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /orders | Create order |
| GET | /orders | Search orders (requires orgId) |
| GET | /orders/search | Search by external ID/number |
| GET | /orders/{orderId} | Get by ID |
| PUT | /orders/{orderId} | Full update |
| PATCH | /orders/{orderId} | Partial update |
| DELETE | /orders/{orderId} | Delete |

### Fulfillments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /orders/{orderId}/fulfillments | Create fulfillment |
| GET | /orders/{orderId}/fulfillments | List fulfillments |
| GET | /orders/{orderId}/fulfillments/search | Search by external ID |
| GET | /orders/{orderId}/fulfillments/{id} | Get by ID |
| PUT | /orders/{orderId}/fulfillments/{id} | Full update |
| PATCH | /orders/{orderId}/fulfillments/{id} | Partial update |
| DELETE | /orders/{orderId}/fulfillments/{id} | Delete |

### Tracking
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /fulfillments/{fulfillmentId}/tracking | Create tracking |
| GET | /fulfillments/{fulfillmentId}/tracking | List tracking |
| GET | /fulfillments/{fulfillmentId}/tracking/search | Search by number |
| GET | /fulfillments/{fulfillmentId}/tracking/{id} | Get by ID |
| PUT | /fulfillments/{fulfillmentId}/tracking/{id} | Full update |
| PATCH | /fulfillments/{fulfillmentId}/tracking/{id} | Partial update |
| DELETE | /fulfillments/{fulfillmentId}/tracking/{id} | Delete |

## API Documentation

Interactive Swagger UI is available at:
- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/api/api-docs

## Query Parameters

All list/search endpoints support:

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| page | int | 0 | 0-based page index |
| size | int | 50 | Page size (max 500) |
| sort | string | updatedAt,desc | Field and direction |
| from | ISO-8601 | - | Start datetime filter |
| to | ISO-8601 | - | End datetime filter |

## Example Requests

### Create Organization
```bash
curl -X POST http://localhost:8080/api/organizations \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Acme Corp",
    "externalId": "ACME-001",
    "status": "ACTIVE"
  }'
```

### Create Website
```bash
curl -X POST http://localhost:8080/api/organizations/{orgId}/websites \
  -H "Content-Type: application/json" \
  -d '{
    "code": "ACME-SHOP",
    "name": "Acme Shop",
    "platform": "SHOPIFY",
    "domain": "shop.acme.com",
    "status": "ACTIVE"
  }'
```

### Create Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orgId": "{orgId}",
    "websiteId": "{websiteId}",
    "externalOrderId": "ORD-2024-001",
    "externalOrderNumber": "1001",
    "status": "CREATED",
    "financialStatus": "PAID",
    "fulfillmentStatus": "UNFULFILLED",
    "customerEmail": "customer@example.com",
    "orderTotal": 99.99,
    "currency": "USD"
  }'
```

## Running Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn test jacoco:report
```

## Health Check

```bash
curl http://localhost:8080/api/actuator/health
```

## Error Handling

All errors return a standard error response:

```json
{
  "timestamp": "2024-01-15T10:30:00.000Z",
  "status": 404,
  "error": "Not Found",
  "message": "Organization not found with id: '...'",
  "path": "/api/organizations/..."
}
```

## Multi-tenancy

Data isolation is enforced at the organization (tenant) level:
- All queries are scoped by tenant ID
- Foreign key constraints prevent cross-tenant data access
- Unique constraints are tenant-scoped

## License

Apache 2.0
