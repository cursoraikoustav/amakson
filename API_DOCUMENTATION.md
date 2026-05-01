# Kart Application API Documentation

## Overview
This is a Spring Boot application for managing items and orders in a shopping kart system. It uses reactive programming with Spring WebFlux and R2DBC for database operations.

## Technologies Used
- Spring Boot 4.0.6
- Spring WebFlux (Reactive Web)
- Spring Data R2DBC
- PostgreSQL Database
- Flyway (Database Migrations)
- Lombok
- ModelMapper

## Database Configuration
The application connects to PostgreSQL with the following configuration:
- URL: `r2dbc:pool:postgresql://localhost:5432/micro?TimeZone=UTC`
- Username: `root`
- Password: `root`

## API Endpoints

### Items API

#### 1. Get All Items
- **Method:** GET
- **Endpoint:** `/items/get`
- **Response:** Flux of ItemDto

```bash
curl -X GET "http://localhost:8080/items/get"
```

#### 2. Generate Sample Items
- **Method:** GET
- **Endpoint:** `/items/generate`
- **Description:** Creates 6 sample items
- **Response:** Mono<Boolean>

```bash
curl -X GET "http://localhost:8080/items/generate"
```

#### 3. Create Item
- **Method:** POST
- **Endpoint:** `/items/create`
- **Content-Type:** application/json
- **Request Body:**
```json
{
  "title": "Sample Item",
  "description": "Sample Description",
  "price": "29.99"
}
```
- **Response:** Mono<ItemDto>

```bash
curl -X POST "http://localhost:8080/items/create" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Sample Item",
    "description": "Sample Description",
    "price": "29.99"
  }'
```

#### 4. Update Item
- **Method:** PUT
- **Endpoint:** `/items/update/{id}`
- **Content-Type:** application/json
- **Request Body:** Same as create
- **Response:** Mono<ItemDto>

```bash
curl -X PUT "http://localhost:8080/items/update/{item-id}" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Item",
    "description": "Updated Description",
    "price": "39.99"
  }'
```

#### 5. Delete Item
- **Method:** DELETE
- **Endpoint:** `/items/delete/{id}`
- **Response:** Mono<Void>

```bash
curl -X DELETE "http://localhost:8080/items/delete/{item-id}"
```

### Orders API

#### 1. Create Order
- **Method:** POST
- **Endpoint:** `/order/create`
- **Content-Type:** application/json
- **Request Body:**
```json
{
  "checkout": true,
  "orderItemDtos": [
    {
      "itemId": "uuid-of-item",
      "quantity": 2
    }
  ]
}
```
- **Response:** Mono<OrderDto>

```bash
curl -X POST "http://localhost:8080/order/create" \
  -H "Content-Type: application/json" \
  -d '{
    "checkout": true,
    "orderItemDtos": [
      {
        "itemId": "550e8400-e29b-41d4-a716-446655440000",
        "quantity": 2
      }
    ]
  }'
```

#### 2. Get Order by ID
- **Method:** GET
- **Endpoint:** `/order/{id}`
- **Response:** Mono<OrderDto>

```bash
curl -X GET "http://localhost:8080/order/{order-id}"
```

#### 3. Get All Orders
- **Method:** GET
- **Endpoint:** `/order/all`
- **Response:** Flux<OrderDto>

```bash
curl -X GET "http://localhost:8080/order/all"
```

#### 4. Update Order
- **Method:** PUT
- **Endpoint:** `/order/{id}`
- **Content-Type:** application/json
- **Request Body:** Same as create
- **Response:** Mono<OrderDto>

```bash
curl -X PUT "http://localhost:8080/order/{order-id}" \
  -H "Content-Type: application/json" \
  -d '{
    "checkout": false,
    "orderItemDtos": [
      {
        "itemId": "550e8400-e29b-41d4-a716-446655440000",
        "quantity": 3
      }
    ]
  }'
```

#### 5. Delete Order
- **Method:** DELETE
- **Endpoint:** `/order/{id}`
- **Response:** Mono<Void>

```bash
curl -X DELETE "http://localhost:8080/order/{order-id}"
```

#### 6. Create Sample Order
- **Method:** POST
- **Endpoint:** `/order/create-sample`
- **Description:** Creates an order with the first available item
- **Response:** Mono<OrderDto>

```bash
curl -X POST "http://localhost:8080/order/create-sample"
```

## Data Models

### ItemDto
```json
{
  "id": "uuid",
  "title": "string",
  "description": "string",
  "price": "string"
}
```

### OrderDto
```json
{
  "id": "uuid",
  "checkout": "boolean",
  "orderItemDtos": [
    {
      "id": "uuid",
      "orderId": "uuid",
      "itemId": "uuid",
      "quantity": "integer"
    }
  ]
}
```

### OrderItemDto
```json
{
  "id": "uuid",
  "orderId": "uuid",
  "itemId": "uuid",
  "quantity": "integer"
}
```

## Testing Workflow

### 1. Start the Application
```bash
./gradlew bootRun
```

### 2. Generate Sample Items
```bash
curl -X GET "http://localhost:8080/items/generate"
```

### 3. Get All Items
```bash
curl -X GET "http://localhost:8080/items/get"
```

### 4. Create an Order
```bash
# First get an item ID from step 3, then:
curl -X POST "http://localhost:8080/order/create" \
  -H "Content-Type: application/json" \
  -d '{
    "checkout": true,
    "orderItemDtos": [
      {
        "itemId": "replace-with-actual-item-id",
        "quantity": 2
      }
    ]
  }'
```

### 5. Get All Orders
```bash
curl -X GET "http://localhost:8080/order/all"
```

### 6. Create Sample Order (Alternative)
```bash
curl -X POST "http://localhost:8080/order/create-sample"
```

## Database Schema

### kart_item
```sql
CREATE TABLE kart_item (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  title VARCHAR(255),
  description TEXT,
  price VARCHAR(50)
);
```

### kart_order
```sql
CREATE TABLE kart_order (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  checkout BOOLEAN NOT NULL
);
```

### kart_order_item
```sql
CREATE TABLE kart_order_item (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  order_id UUID REFERENCES kart_order(id),
  item_id UUID REFERENCES kart_item(id),
  quantity INTEGER NOT NULL
);
```

## Notes
- All UUIDs are auto-generated using the `InsertIdCallBack` which implements `BeforeConvertCallback`
- The application uses reactive programming throughout for better performance
- Database migrations are handled by Flyway
- All endpoints return reactive types (Mono/Flux)
