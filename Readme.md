# Identity Service

(User Management Microservice)

---

# 1. Objective

Build a standalone Spring Boot microservice responsible for:

* User management
* Role assignment
* Soft delete + restore
* JPA auditing
* Custom prefixed ID generation
* Flyway-based schema management
* Validation & custom validators
* Standard API response structure
* Global exception handling
* Unit and slice testing

Security (JWT, filters, method-level authorization) will be added in a later phase.

---

# 2. Service Overview

Service Name: identity-service
Port: 8081
Database: MariaDB
Build Tool: Maven
Java Version: 21
Spring Boot: 3.x

This service owns and manages the `user` table.
No other service may access this database.

---

# 3. Responsibilities

### Functional

* Create user
* Get user by ID
* Get user by email
* List users (pagination)
* Soft delete user
* Restore user

### Non-Functional

* Input validation
* Centralized exception handling
* Auditing
* Database versioning via Flyway
* Clean layering
* Test coverage

---

# 4. High-Level Architecture

Client
→ Identity Controller
→ Service Layer
→ Repository Layer
→ MariaDB

---

# 5. Package Structure

```
com.identity
  config
  controller
  service
  repository
  entity
  dto
  mapper
  validation
  exception
  response
  audit
  common
```

---

# 6. Database Design

Database Name: identity_db

---

# 6.1 Table: users

| Column     | Type         | Constraints      |
| ---------- | ------------ | ---------------- |
| id         | varchar(20)  | PK               |
| email      | varchar(100) | unique, not null |
| password   | varchar(255) | not null         |
| role       | varchar(30)  | not null         |
| deleted    | boolean      | default false    |
| created_at | timestamp    | not null         |
| updated_at | timestamp    | not null         |
| created_by | varchar(50)  | nullable         |
| updated_by | varchar(50)  | nullable         |

---

# 7. Flyway Migration Plan

Location:
`src/main/resources/db/migration`

File:

V1__create_users_table.sql

Content:

* Create users table
* Add unique constraint on email
* Add indexes

Flyway should run automatically on application startup.

---

# 8. Entity Design

## 8.1 BaseAuditableEntity

Fields:

* createdAt
* updatedAt
* createdBy
* updatedBy

Annotations:

* @MappedSuperclass
* @EntityListeners(AuditingEntityListener.class)

---

## 8.2 User Entity

Annotations:

* @Entity
* @Table(name = "users")
* @SQLDelete
* @Where(clause = "deleted = false")

Fields:

* id (custom generator)
* email
* password
* role (Enum)
* deleted (boolean)
* extends BaseAuditableEntity

---

# 9. Custom ID Generator

Goal:
Readable, prefixed IDs.

Example:
USR-00001

---

## 9.1 Custom Annotation

@CustomId(prefix = "USR")

---

## 9.2 Hibernate IdentifierGenerator

Logic:

* Fetch max existing numeric suffix
* Increment
* Format to 5 digits
* Concatenate prefix

Example:
USR-00023

Teaching Focus:

* Hibernate internals
* IdentifierGenerator implementation
* Annotation-driven configuration

---

# 10. Auditing Configuration

Enable:

@EnableJpaAuditing

Implement:

AuditorAware<String>

For now:
Return "SYSTEM"

Later:
Integrate with SecurityContext.

---

# 11. Soft Delete Strategy

Use:

@SQLDelete(sql = "UPDATE users SET deleted = true WHERE id = ?")
@Where(clause = "deleted = false")

Restore Logic:

Custom repository method:
UPDATE users SET deleted = false WHERE id = ?

Also provide:
findIncludingDeleted() method.

---

# 12. DTO Design

We never expose entities.

---

## 12.1 CreateUserRequest

* email
* password
* role

Validation:

* @Email
* @NotBlank
* @Size(min = 8) for password

---

## 12.2 UserResponse

* id
* email
* role
* createdAt

---

## 12.3 UpdateUserRequest (Optional Later)

---

# 13. Validation

Standard:

* @NotBlank
* @Email
* @Size

Custom:

### UniqueEmail Validator

Annotation:
@UniqueEmail

Validator:
Checks repository before save.

Teaching Focus:

* ConstraintValidator
* Spring bean injection in validators

---

# 14. Repository Layer

Interface:
UserRepository extends JpaRepository<User, String>

Custom methods:

* Optional<User> findByEmail(String email)
* Page<User> findAllByDeletedFalse(Pageable pageable)

Optional custom query for restore.

---

# 15. Service Layer

Interface:
UserService

Methods:

* createUser(CreateUserRequest request)
* getUserById(String id)
* getUserByEmail(String email)
* listUsers(Pageable pageable)
* deleteUser(String id)
* restoreUser(String id)

Responsibilities:

* Validation
* Business rules
* Mapping
* Exception throwing
* Logging

---

# 16. Exception Handling

Custom Exceptions:

* ResourceNotFoundException
* BusinessException
* DuplicateResourceException

Global Handler:

@RestControllerAdvice

Handle:

* MethodArgumentNotValidException
* ConstraintViolationException
* RuntimeException

---

# 17. Standard API Response Template

All controllers return:

`GenericResponse<T>`
```json

Success:

{
    "success": true,
    "data": {},
    "timestamp": ""
}

Error:

{
    "success": false,
    "errorCode": "",
    "message": "",
    "details": [],
    "timestamp": ""
}
```

---

# 18. REST API Design

Base Path:
`/api/v1/users`

---

## Create User

`POST /api/v1/users`

Request:
`CreateUserRequest`

Response:
`UserResponse`

---

## Get User By ID

`GET /api/v1/users/{id}`

---

## Get User By Email

`GET /api/v1/users/email/{email}`

---

## List Users

`GET /api/v1/users?page=0&size=10`

---

## Soft Delete

`DELETE /api/v1/users/{id}`

---

## Restore

`PATCH /api/v1/users/{id}/restore`

---

# 19. OpenAPI Documentation

Expose:
`/swagger-ui.html`

Annotate:

* @Operation
* @ApiResponse
* @Schema

Group name:
Identity APIs

---

# 20. Profiles

- application.yml
- application-dev.yml
- application-test.yml

---

## Dev Profile

* MariaDB
* SQL logging enabled

---

## Test Profile

* H2
* Flyway enabled
* @ActiveProfiles("test")

---

# 21. Logging Strategy

Use SLF4J.

Log:

* User creation
* Deletion
* Restore
* Errors

No sensitive data in logs.

---

# 22. Testing Strategy

---

## 22.1 Repository Testing

@DataJpaTest

Test:

* Unique constraint
* Soft delete behavior
* Restore logic

---

## 22.2 Service Testing

Mockito

Test:

* Successful creation
* Duplicate email
* Not found scenarios

---

## 22.3 Controller Testing

@WebMvcTest

Test:

* Validation errors
* Success responses
* Error template structure

---

# 23. Non-Functional Requirements

* No entity exposure
* No shared database
* Clean layering
* Minimum 80% coverage recommended
* Proper exception propagation
* Idempotent delete operations

---

# 24. Future Enhancements (Not Now)

* JWT authentication
* Password hashing
* Role-based access control
* Method-level security
* Event publishing (user created)

---

# 25. Implementation Order

1. Project creation
2. Flyway setup
3. Entity + auditing
4. Custom ID generator
5. Repository
6. DTO + validation
7. Service
8. Controller
9. Exception handling
10. Response wrapper
11. OpenAPI
12. Tests
