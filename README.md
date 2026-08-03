# Glenwood E-Commerce Backend

A layered Spring Boot 4.1.0 REST API for a simple e-commerce platform,
built with Java 17, Gradle, MySQL, Spring Data JPA, Hibernate, and Lombok.

## Architecture

```
Controller -> Service -> Repository -> Entity
                 |
                DTO (manual mapping, no passwords exposed)
                 |
             Exception -> GlobalExceptionHandler (@RestControllerAdvice)
```

Base package: `com.glenwood.ecommerce`

## Prerequisites

- JDK 17+
- MySQL 8+ running locally
- IntelliJ IDEA (recommended)
- Postman (for API testing — collection not included in this download,
  ask if you'd like it added back in)

## Setup

1. **Create/verify MySQL access.** The app will auto-create the
   `ecommerce_db` schema on first run (via `createDatabaseIfNotExist=true`),
   but MySQL itself must already be running and reachable.

2. **Update credentials** in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=root
   ```
   Change these to match your local MySQL setup.

3. **Open in IntelliJ IDEA**: File -> Open -> select the `ecommerce-backend`
   folder. IntelliJ will detect the Gradle project and import it automatically.

4. **Run** `EcommerceBackendApplication.java` (or `./gradlew bootRun` from
   the terminal). The app starts on **port 8081**.

## Base URL

```
http://localhost:8081
```

## API Endpoints

| Feature | Method | Endpoint |
|---|---|---|
| Register user | POST | `/api/users/register` |
| Login | POST | `/api/users/login` |
| Get user profile | GET | `/api/users/{userId}` |
| Add category | POST | `/api/categories` |
| View all categories | GET | `/api/categories` |
| Add product | POST | `/api/products` |
| View/browse products | GET | `/api/products` or `/api/products?categoryId={id}` |
| Get product by id | GET | `/api/products/{productId}` |
| Update product | PUT | `/api/products/{productId}` |
| Delete product | DELETE | `/api/products/{productId}` |
| Place order | POST | `/api/orders` |
| Cancel order | PUT | `/api/orders/{orderId}/cancel` |
| Get order by id | GET | `/api/orders/{orderId}` |
| View order history | GET | `/api/orders/history/{userId}` |
| Make payment | POST | `/api/payments` |
| View payment details | GET | `/api/payments/order/{orderId}` |

## Business Rules Implemented

- Unique email enforced at registration (`DuplicateEmailException` -> 409)
- Login validated against stored credentials (`InvalidLoginException` -> 401)
- Stock checked before order placement (`ProductUnavailableException` -> 409)
- Stock reduced on successful order placement
- Stock restored on order cancellation
- Payment amount must exactly match order total (`InvalidPaymentException` -> 400)
- Order status moves PENDING -> CONFIRMED only after successful payment
- Empty-cart checkout blocked (`EmptyCartException` -> 400)
- Duplicate pending orders for the same user+product blocked (`DuplicateOrderException` -> 409)
- Concurrent order placement guarded via JPA optimistic locking (`@Version` on `Product`)
- Full order history returned per user, most recent first

## Notes

- Passwords are **never** included in any API response — `UserDTO`
  responses are built without ever populating the `password` field.
- All exceptions are handled centrally via `GlobalExceptionHandler`
  (`@RestControllerAdvice`), returning a consistent JSON error shape:
  ```json
  {
    "timestamp": "...",
    "status": 404,
    "error": "Not Found",
    "message": "...",
    "path": "/api/..."
  }
  ```
- Dependency injection is constructor-based throughout — no `@Autowired`.
