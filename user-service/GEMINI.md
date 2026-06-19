# User Service - Initial Project Setup

## Project Information

Build a production-ready User Service for a Digital Payment Processing Platform.

### Technology Stack

* Java 21
* Spring Boot 4.1.0
* Spring Security
* Spring Data JPA
* PostgreSQL
* Flyway
* Lombok
* Maven

### Base Package

```text
com.example.userservice
```

---

# Create Package Structure

Under:

```text
src/main/java/com/example/userservice
```

Create:

```text
config
controller
dto
dto/request
dto/response
entity
repository
service
service/impl
security
exception
mapper
util
```

---

# Create Resource Structure

Under:

```text
src/main/resources
```

Create:

```text
db
db/migration
```

---

# Create Files

## Configuration

Create:

```text
config/SecurityConfig.java
config/OpenApiConfig.java
config/JpaConfig.java
```

---

## Controllers

Create:

```text
controller/AuthController.java
controller/UserController.java
```

---

## DTO Request Objects

Create:

```text
dto/request/RegisterRequest.java
dto/request/LoginRequest.java
dto/request/RefreshTokenRequest.java
dto/request/UpdateUserRequest.java
```

---

## DTO Response Objects

Create:

```text
dto/response/AuthResponse.java
dto/response/UserResponse.java
dto/response/ErrorResponse.java
```

---

## Entities

Create:

```text
entity/User.java
entity/Role.java
entity/RefreshToken.java
```

---

## Repository Layer

Create:

```text
repository/UserRepository.java
repository/RoleRepository.java
repository/RefreshTokenRepository.java
```

---

## Service Layer

Create:

```text
service/AuthService.java
service/UserService.java
```

Create implementations:

```text
service/impl/AuthServiceImpl.java
service/impl/UserServiceImpl.java
```

---

## Security Layer

Create:

```text
security/JwtUtil.java
security/JwtAuthenticationFilter.java
security/CustomUserDetailsService.java
security/CustomUserDetails.java
```

---

## Exception Layer

Create:

```text
exception/GlobalExceptionHandler.java
exception/UserNotFoundException.java
exception/EmailAlreadyExistsException.java
exception/InvalidCredentialsException.java
```

---

## Mapper

Create:

```text
mapper/UserMapper.java
```

---

## Utility

Create:

```text
util/Constants.java
```

---

# Database Tables

Create Flyway Migration:

```text
src/main/resources/db/migration/V1__create_user_tables.sql
```

Create tables:

### users

Columns:

```text
id UUID PRIMARY KEY
email VARCHAR(255) UNIQUE NOT NULL
password_hash VARCHAR(255) NOT NULL
full_name VARCHAR(255)
phone VARCHAR(20)
status VARCHAR(20)
created_at TIMESTAMP
updated_at TIMESTAMP
```

### roles

Columns:

```text
id UUID PRIMARY KEY
name VARCHAR(50) UNIQUE
```

### user_roles

Columns:

```text
user_id UUID
role_id UUID
```

### refresh_tokens

Columns:

```text
id UUID PRIMARY KEY
user_id UUID
token VARCHAR(512)
expires_at TIMESTAMP
revoked BOOLEAN
```

---

# REST APIs

## Authentication

POST

```text
/api/v1/auth/register
```

POST

```text
/api/v1/auth/login
```

POST

```text
/api/v1/auth/refresh
```

POST

```text
/api/v1/auth/logout
```

---

## User

GET

```text
/api/v1/users/{id}
```

PUT

```text
/api/v1/users/{id}
```

---

# Security Requirements

Implement:

* BCrypt Password Encoding
* JWT Access Token
* Refresh Token
* Stateless Session
* Spring Security Filter Chain
* Role Based Access Control

Roles:

```text
ROLE_USER
ROLE_ADMIN
ROLE_MERCHANT
```

---

# Actuator

Expose:

```properties
management.endpoints.web.exposure.include=*
```

---

# PostgreSQL Configuration

Use:

```properties
server.port=8081

spring.datasource.url=jdbc:postgresql://localhost:5432/payment_user_db
spring.datasource.username=payment_admin
spring.datasource.password=Test@123

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true

spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

---

# Acceptance Criteria

Application should:

* Start successfully on port 8081
* Execute Flyway migration
* Create all tables
* Health endpoint returns UP
* Register API stores user in PostgreSQL
* Password stored encrypted using BCrypt
* Login returns JWT token
* Refresh token flow works
* Security enabled for all endpoints except auth APIs
* Code follows clean architecture and SOLID principles
* Use constructor injection only
* No field injection
* Add validation annotations on DTOs
* Add Lombok annotations where appropriate
* Add Javadoc on public methods
* Generate complete compilable code

```
```
