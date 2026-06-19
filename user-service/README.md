# User Service

## Overview

User Service is the Authentication and User Management microservice of the Digital Payment Processing Platform.

This service is responsible for:

* User Registration
* User Login
* JWT Authentication
* Refresh Token Management
* Logout
* User Profile APIs
* Role-Based Access Control (RBAC)

---

# Technology Stack

| Component             | Technology         |
| --------------------- | ------------------ |
| Language              | Java 21            |
| Framework             | Spring Boot        |
| Security              | Spring Security    |
| Authentication        | JWT                |
| Database              | PostgreSQL 17      |
| ORM                   | Spring Data JPA    |
| Migration             | Flyway             |
| Build Tool            | Maven              |
| Validation            | Jakarta Validation |
| Boilerplate Reduction | Lombok             |

---

# Service Information

| Property         | Value               |
| ---------------- | ------------------- |
| Service Name     | user-service        |
| Port             | 8081                |
| Database         | payment_user_db     |
| Schema Migration | Flyway              |
| Authentication   | JWT + Refresh Token |

---

# Database Schema

## users

| Column        | Type      |
| ------------- | --------- |
| id            | UUID      |
| email         | VARCHAR   |
| password_hash | VARCHAR   |
| full_name     | VARCHAR   |
| phone         | VARCHAR   |
| status        | VARCHAR   |
| created_at    | TIMESTAMP |
| updated_at    | TIMESTAMP |

---

## roles

| Column | Type    |
| ------ | ------- |
| id     | UUID    |
| name   | VARCHAR |

Default Roles:

* ROLE_USER
* ROLE_ADMIN
* ROLE_MERCHANT

---

## user_roles

Many-to-Many mapping table.

| Column  |
| ------- |
| user_id |
| role_id |

---

## refresh_tokens

| Column     | Type      |
| ---------- | --------- |
| id         | UUID      |
| user_id    | UUID      |
| token      | VARCHAR   |
| expires_at | TIMESTAMP |
| revoked    | BOOLEAN   |

---

# Folder Structure

```text
src/main/java/com/example/user_service

├── config
│   └── SecurityConfig
│
├── controller
│   ├── AuthController
│   └── UserController
│
├── dto
│   ├── request
│   │   ├── RegisterRequest
│   │   ├── LoginRequest
│   │   └── RefreshTokenRequest
│   │
│   └── response
│       ├── AuthResponse
│       └── UserProfileResponse
│
├── entity
│   ├── User
│   ├── Role
│   ├── RefreshToken
│   └── UserStatus
│
├── exception
│   ├── EmailAlreadyExistsException
│   ├── InvalidCredentialsException
│   └── GlobalExceptionHandler
│
├── repository
│   ├── UserRepository
│   ├── RoleRepository
│   └── RefreshTokenRepository
│
├── security
│   ├── JwtUtil
│   ├── JwtAuthenticationFilter
│   └── CustomUserDetailsService
│
├── service
│   ├── AuthService
│   └── impl
│       └── AuthServiceImpl
│
└── UserServiceApplication
```

---

# Authentication Flow

```text
Register
    ↓
Create User
    ↓
Assign ROLE_USER
    ↓
Generate JWT
    ↓
Generate Refresh Token
    ↓
Save Refresh Token
    ↓
Return Tokens
```

---

# Login Flow

```text
Login Request
    ↓
Validate Email
    ↓
Validate Password
    ↓
Generate JWT
    ↓
Generate Refresh Token
    ↓
Save Refresh Token
    ↓
Return Tokens
```

---

# JWT Flow

```text
Client
   ↓
Authorization: Bearer <token>
   ↓
JwtAuthenticationFilter
   ↓
Validate Token
   ↓
Load User
   ↓
Security Context
   ↓
Protected APIs
```

---

# APIs

## Register User

### Endpoint

```http
POST /api/v1/auth/register
```

### Request

```json
{
  "email":"user@test.com",
  "password":"Password@123",
  "fullName":"John Doe",
  "phone":"9876543210"
}
```

### Response

```json
{
  "accessToken":"jwt-token",
  "refreshToken":"refresh-token",
  "email":"user@test.com",
  "message":"User registered successfully"
}
```

---

## Login

### Endpoint

```http
POST /api/v1/auth/login
```

### Request

```json
{
  "email":"user@test.com",
  "password":"Password@123"
}
```

### Response

```json
{
  "accessToken":"jwt-token",
  "refreshToken":"refresh-token",
  "email":"user@test.com",
  "message":"Login successful"
}
```

---

## Refresh Token

### Endpoint

```http
POST /api/v1/auth/refresh
```

### Request

```json
{
  "refreshToken":"refresh-token"
}
```

### Response

```json
{
  "accessToken":"new-access-token",
  "refreshToken":"refresh-token",
  "email":"user@test.com",
  "message":"Token refreshed"
}
```

---

## Logout

### Endpoint

```http
POST /api/v1/auth/logout
```

### Request

```json
{
  "refreshToken":"refresh-token"
}
```

### Response

```http
200 OK
```

---

## Current User

### Endpoint

```http
GET /api/v1/users/me
```

### Header

```http
Authorization: Bearer <jwt-token>
```

### Response

```json
{
  "email":"user@test.com",
  "fullName":"John Doe",
  "phone":"9876543210",
  "status":"ACTIVE"
}
```

---

# Security

Implemented:

* BCrypt Password Encryption
* JWT Authentication
* Stateless Sessions
* Role-Based Access Control
* Refresh Tokens
* Logout Token Revocation
* Protected APIs

---

# Flyway Migration

Migration Files:

```text
src/main/resources/db/migration
```

Current Version:

```text
V1__create_user_tables.sql
```

Creates:

* users
* roles
* user_roles
* refresh_tokens

---

# Future Enhancements

## Phase 2

* Change Password
* Update Profile
* Email Verification
* Forgot Password
* OTP Verification

## Phase 3

* Multi-Factor Authentication
* Device Management
* Login History
* Audit Logs

---

# Integration with Other Services

This service will be consumed by:

* Wallet Service
* Payment Service
* Notification Service
* API Gateway

JWT generated by User Service will be used by all downstream microservices.

---

# Project Status

Version: v1.0

Completed:

* User Registration
* User Login
* JWT Authentication
* Refresh Token
* Logout
* Current User API
* Role Management
* PostgreSQL Integration
* Flyway Migration

Status: Production-ready MVP
