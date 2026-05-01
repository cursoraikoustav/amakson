# Kart Application - Complete CRUD API with Industry Standards

## Overview
This Spring Boot application provides a complete CRUD API for managing items and orders in a shopping kart system. All operations are fully reactive using Spring WebFlux and R2DBC, following industry-level coding standards with comprehensive exception handling, validation, and documentation.

## What's Implemented - Industry Level Standards

### ✅ **Exception Handling & Global Error Management**
- **Custom Exceptions**: `BaseException`, `ResourceNotFoundException`, `BadRequestException`, `ValidationException`, `InternalServerException`
- **Global Exception Handler**: `@RestControllerAdvice` with standardized error responses
- **Error Response DTO**: Consistent JSON error format with timestamps and request paths

### ✅ **Comprehensive Validation**
- **DTO Validation**: Jakarta Bean Validation with `@Valid`, `@NotBlank`, `@NotNull`, `@Min`, `@Size`
- **Business Logic Validation**: Custom validation in service layer with meaningful error messages
- **Input Sanitization**: Proper validation of UUIDs, numeric values, and string lengths

### ✅ **Constants Management**
- **Constants.java**: Centralized string constants to avoid magic strings
- **Type Safety**: Compile-time checking for all constant values
- **Maintainability**: Easy to update and manage all string literals

### ✅ **Google Java Style Guide Compliance**
- **Javadoc Documentation**: Comprehensive documentation for all public classes, methods, and fields
- **Exception Documentation**: `@throws` declarations for all possible exceptions
- **Parameter Documentation**: Detailed `@param` and `@return` descriptions
- **Code Formatting**: Consistent indentation, naming conventions, and structure

### ✅ **Reactive Programming Excellence**
- **Full Reactive Stack**: All operations return `Mono`/`Flux` for non-blocking I/O
- **Proper Error Propagation**: Reactive error handling with `switchIfEmpty` and `onErrorResume`
- **Cascade Operations**: Proper handling of related entity operations

### ✅ **Complete CRUD Operations**
- **Items API**: Full CRUD (Create, Read, Update, Delete) + bulk generation
- **Orders API**: Full CRUD with proper order-item relationships and cascade operations

### ✅ **Industry-Level Code Quality**
- **SLF4J Logging**: Structured logging with appropriate log levels
- **Dependency Injection**: Proper constructor injection with final fields
- **Immutable DTOs**: Builder pattern with Lombok for thread safety
- **Separation of Concerns**: Clear separation between controllers, services, and repositories

## API Endpoints Summary

### Items API (`/items`)
- `GET /items/get` - Get all items
- `GET /items/{id}` - Get item by ID
- `POST /items/generate` - Generate sample items
- `POST /items/create` - Create new item (validated)
- `PUT /items/update/{id}` - Update existing item (validated)
- `DELETE /items/delete/{id}` - Delete item

### Orders API (`/order`)
- `POST /order/create` - Create new order (validated)
- `GET /order/{id}` - Get order by ID with items
- `GET /order/all` - Get all orders with items
- `PUT /order/{id}` - Update existing order (validated)
- `DELETE /order/{id}` - Delete order with cascade
- `POST /order/create-sample` - Create sample order

## Error Response Format

```json
{
  "status": 404,
  "message": "Item not found with id: 123e4567-e89b-12d3-a456-426614174000",
  "path": "/items/123e4567-e89b-12d3-a456-426614174000",
  "timestamp": "2024-01-15 10:30:00"
}
```

## Validation Examples

### Item Creation Request
```json
{
  "title": "Wireless Headphones",
  "description": "High-quality wireless headphones with noise cancellation",
  "price": "199.99"
}
```

### Order Creation Request
```json
{
  "checkout": true,
  "orderItemDtos": [
    {
      "itemId": "123e4567-e89b-12d3-a456-426614174000",
      "quantity": 2
    }
  ]
}
```

## Testing Documentation

### 1. API Documentation
📄 `API_DOCUMENTATION.md` - Complete API reference with examples

### 2. Automated Test Scripts
- 🐧 `test_api.sh` - Bash script for Linux/Mac testing
- 🪟 `test_api.bat` - Batch script for Windows testing

### 3. Postman Collection
📬 `Kart_API_Postman_Collection.json` - Import into Postman for GUI testing

**Features:**
- ✅ Dynamic variable setting from API responses
- ✅ Automatic `item_id` and `order_id` population
- ✅ Pre-configured with working UUID values
- ✅ Test scripts for variable management

**Usage:**
1. Import the collection into Postman
2. Run requests in order (Create Item → Create Order → etc.)
3. Variables are automatically updated from successful responses

## Quick Start

### 1. Database Setup
Run the automated database setup script:

**Linux/Mac:**
```bash
chmod +x setup_database.sh
./setup_database.sh
```

**Windows:**
```cmd
setup_database.bat
```

**Or manually:**
```bash
# Create database
createdb micro

# Or using psql:
psql -c "CREATE DATABASE micro;"
psql -c "CREATE USER root WITH PASSWORD 'root';"
psql -c "GRANT ALL PRIVILEGES ON DATABASE micro TO root;"
```

### 2. Start the Application
```bash
./gradlew bootRun
```

### 3. Verify Database Migration
On startup, you should see Flyway migration logs:
```
INFO  --- o.f.c.i.database.base.DatabaseType    : Database: jdbc:postgresql://localhost:5432/micro (PostgreSQL 15.0)
INFO  --- o.f.core.internal.command.DbMigrate    : Migrating schema "public" to version "1"
INFO  --- o.f.core.internal.command.DbMigrate    : Successfully applied 1 migration to schema "public"
```

### 4. Generate Sample Data
```bash
curl -X POST "http://localhost:8080/items/generate"
```

### 5. Create a Sample Order
```bash
curl -X POST "http://localhost:8080/order/create-sample"
```

### 6. Run Automated Tests
```bash
# Linux/Mac
./test_api.sh

# Windows
test_api.bat
```

## Architecture Highlights

### Exception Hierarchy
```
BaseException (abstract)
├── ResourceNotFoundException (404)
├── BadRequestException (400)
├── ValidationException (400)
└── InternalServerException (500)
```

### Validation Layers
1. **Controller Level**: `@Valid` annotation validation
2. **Service Level**: Business logic validation with custom exceptions
3. **Global Level**: Exception handler converts to standardized responses

### Reactive Flow
```
Controller → Service → Repository → Database
    ↓         ↓         ↓         ↓
   Mono     Mono      Mono      R2DBC
    ↓         ↓         ↓         ↓
 Response ←  DTO  ←  Entity  ←  Result
```

## Dependencies & Technologies

- **Spring Boot 4.0.6**: Latest Spring Boot with WebFlux
- **Spring WebFlux**: Reactive web framework
- **Spring Data R2DBC**: Reactive database access
- **PostgreSQL**: Primary database
- **Flyway**: Database migrations
- **Jakarta Validation**: Bean validation
- **Lombok**: Code generation
- **ModelMapper**: Object mapping
- **SLF4J**: Logging facade

## Code Quality Standards Implemented

- ✅ **SOLID Principles**: Single responsibility, open/closed, etc.
- ✅ **DRY Principle**: No code duplication
- ✅ **KISS Principle**: Keep it simple and straightforward
- ✅ **Fail Fast**: Immediate validation and error reporting
- ✅ **Consistent Naming**: CamelCase, meaningful names
- ✅ **Comprehensive Logging**: Debug, info, warn, error levels
- ✅ **Thread Safety**: Immutable DTOs, reactive streams
- ✅ **Documentation**: Javadoc for all public APIs

## Validation Setup

### Dependencies Added
The following validation dependencies have been added to `build.gradle`:

```gradle
// Validation dependencies - Required for Jakarta Bean Validation with Hibernate Validator
implementation 'org.springframework.boot:spring-boot-starter-validation'
implementation 'jakarta.validation:jakarta.validation-api:3.0.2'
implementation 'org.hibernate.validator:hibernate-validator:8.0.1.Final'
implementation 'org.glassfish:jakarta.el:4.0.2'
```

### Validation Configuration
- `ValidationConfig.java` provides proper configuration for both MVC and WebFlux validation
- Global exception handler converts validation errors to standardized responses
- All DTOs include Jakarta Bean Validation annotations

### Validation Annotations Used
- `@Valid` - Controller method parameter validation
- `@NotBlank` - String fields cannot be null or empty
- `@NotNull` - Object fields cannot be null
- `@Size` - String length constraints
- `@Min` - Minimum numeric values

### Testing Validation

**Test invalid item creation (should return 400):**
```bash
curl -X POST "http://localhost:8080/items/create" \
  -H "Content-Type: application/json" \
  -d '{}'
```

**Expected response:**
```json
{
  "status": 400,
  "message": "Validation failed",
  "details": "title: Item title is required; description: Item description is required; price: Item price is required",
  "path": "/items/create",
  "timestamp": "2024-01-15 10:30:00"
}
```

**Test valid item creation (should return 201):**
```bash
curl -X POST "http://localhost:8080/items/create" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Wireless Headphones",
    "description": "High-quality wireless headphones",
    "price": "199.99"
  }'
```

## Database Setup

### Prerequisites
- **PostgreSQL 12+** running on localhost:5432
- **Database**: `micro` (must be created manually first)
- **Username**: `root`
- **Password**: `root`

### Step 1: Create Database
First, create the database manually:

**Using psql:**
```bash
# Connect to PostgreSQL
psql -U postgres

# Create database and user
CREATE DATABASE micro;
CREATE USER root WITH PASSWORD 'root';
GRANT ALL PRIVILEGES ON DATABASE micro TO root;
\q
```

**Using createdb (if available):**
```bash
createdb -U postgres micro
```

### Step 2: Verify Database Connection
Test the connection:
```bash
psql -h localhost -p 5432 -U root -d micro -c "SELECT version();"
```

### Step 3: Start Application
```bash
./gradlew bootRun
```

### Database Initialization
The application uses **Flyway** for database migrations. On startup, you should see:

```
INFO --- o.f.c.i.database.base.DatabaseType : Database: jdbc:postgresql://localhost:5432/micro (PostgreSQL 15.0)
INFO --- o.f.core.internal.command.DbMigrate : Migrating schema "public" to version "1"
INFO --- o.f.core.internal.command.DbMigrate : Successfully applied 1 migration to schema "public"
```

### Migration Files
📁 `src/main/resources/db/migration/V1__Create_Initial_Tables.sql`

**Tables Created:**
- `public.kart_item` - Stores item information
- `public.kart_order` - Stores order information  
- `public.kart_order_item` - Junction table for order-item relationships

### Troubleshooting

**If you see "relation 'kart_order' does not exist":**
1. Check that the database `micro` exists
2. Verify Flyway migration logs during startup
3. Ensure PostgreSQL user `root` has permissions on the database

**If Flyway doesn't run:**
1. Check that `spring.flyway.enabled=true`
2. Verify migration file location: `src/main/resources/db/migration/`
3. Check Flyway logs with `logging.level.org.flywaydb=DEBUG`

### Flyway Configuration
```properties
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
spring.flyway.schemas=public
spring.flyway.baseline-on-migrate=true
spring.flyway.validate-on-migrate=true
```
