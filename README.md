# SecTokens

A stateless JWT-based authentication backend built with **Spring Boot 4**, **Spring Security**, and **MySQL**. It provides user registration, login, and access token refresh endpoints, secured with a custom JWT filter pipeline.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.7 |
| Security | Spring Security (stateless) |
| ORM | Spring Data JPA + Hibernate |
| Database | MySQL |
| JWT | JJWT 0.12.5 |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Utilities | Lombok |

---

## Project Structure

```
src/main/java/com/example/SecTokens/
├── auditing/                   # JPA auditing (createdAt, updatedAt, createdBy, updatedBy)
│   ├── AuditEntity.java
│   ├── AuditorAwareImpl.java
│   └── JpaAuditingConfig.java
├── auth/                       # Custom Spring Security authentication components
│   ├── CustomAuthenticationProvider.java
│   └── CustomUserDetailsService.java
├── config/
│   ├── SecurityConfig.java     # Security filter chain, CORS, session policy, auth manager
│   └── OpenApiConfig.java      # Swagger / OpenAPI configuration
├── controller/
│   ├── auth/AuthController.java  # /auth/** endpoints (login, register, refresh-token)
│   └── TestController.java       # Protected test endpoint /test
├── dto/                        # Request / Response DTOs
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── TokenResponse.java
│   ├── RefreshRequest.java
│   ├── RefreshResponse.java
│   └── GlobalResponse.java
├── entities/
│   └── UserEntity.java         # User JPA entity (extends AuditEntity)
├── exception/
│   ├── authHandle/
│   │   ├── CustomAccessDeniedHandler.java
│   │   └── CustomAuthenticationEntryPoint.java
│   ├── ErrorResponse.java
│   └── GlobalExceptionHandler.java
├── filters/
│   └── JwtTokenValidatorFilter.java  # Validates Bearer token on every request
├── repository/
│   └── UserRepository.java
├── service/
│   ├── authService.java        # Registration, login, and token refresh logic
│   └── jwtService.java         # JWT generation, validation, and claims extraction
├── utils/
│   ├── Constants.java          # JWT secret, header name, expiration values
│   └── enums/Role.java         # USER | ADMIN | SYSTEM
└── SecTokensApplication.java
```

---

## Authentication Flow

### 1. Registration — `POST /auth/register`

```
Client → POST /auth/register { email, password, userName, role? }
         ↓
    authService.RegisterUser()
         ↓
    Check email uniqueness → UserRepository.existsByEmail()
         ↓
    Encode password (BCrypt) → save UserEntity
         ↓
    Auto-login via loginProcess()
         ↓
    Return TokenResponse { accessToken, refreshToken, userName, role }
```

### 2. Login — `POST /auth/login`

```
Client → POST /auth/login { email, password }
         ↓
    authService.loginProcess()
         ↓
    AuthenticationManager.authenticate()
         → CustomAuthenticationProvider
             → CustomUserDetailsService.loadUserByUsername()
             → BCrypt password verification
         ↓
    SecurityContextHolder ← authenticated principal
         ↓
    jwtService.generateAccessToken()   (expires in 1 hour)
    jwtService.generateRefreshToken()  (expires in 30 days)
         ↓
    Return TokenResponse { accessToken, refreshToken, userName, role }
```

### 3. Accessing Protected Endpoints

```
Client → GET /test
         Authorization: Bearer <accessToken>
         ↓
    JwtTokenValidatorFilter (OncePerRequestFilter)
         ↓
    Extract Bearer token → jwtService.validateToken()
         ↓
    Parse claims → set Authentication in SecurityContextHolder
         ↓
    Request reaches controller → 200 OK
```

If the token is missing, blank, or invalid, the filter returns `401 Unauthorized` immediately.

### 4. Token Refresh — `POST /auth/refresh-token`

```
Client → POST /auth/refresh-token { refreshToken }
         ↓
    authService.refreshToken()
         ↓
    jwtService.isTokenValid() — checks expiration
         ↓
    Extract claims (email, userName, authorities)
         ↓
    Verify user still exists in DB
         ↓
    Issue new access token (1 hour)
         ↓
    Return RefreshResponse { newAccessToken }
```

---

## Token Details

| Token | Expiration | Claims |
|---|---|---|
| Access Token | 1 hour | email, userName, authorities, issuer, subject |
| Refresh Token | 30 days | email, userName, authorities, issuer, subject |

Tokens are signed with HMAC-SHA using the secret defined in `Constants.JWT_SECRET_DEFAULT_VALUE`.  
> ⚠️ This project isn't for production level it's only for apply the concept of security flow.

---

## API Endpoints

| Method | Path | Auth Required | Description |
|---|---|---|---|
| POST | `/auth/register` | No | Register new user |
| POST | `/auth/login` | No | Login and get tokens |
| POST | `/auth/refresh-token` | No | Refresh access token |
| GET | `/test` | Yes (Bearer) | Protected test endpoint |
| GET | `/swagger-ui/**` | No | Swagger UI |
| GET | `/v3/api-docs/**` | No | OpenAPI spec |

---

## User Roles

| Role | Description |
|---|---|
| `USER` | Default role assigned on registration |
| `ADMIN` | Administrative role |
| `SYSTEM` | Internal system-level role |

---

## Setup & Running

### Prerequisites

- Java 21+
- Maven 3.9+
- MySQL running instance

### 1. Configure Environment Variables

Set the following environment variables before running:

```bash
DATABASE_URL=jdbc:mysql://localhost:3306/your_db_name
DATABASE_NAME=your_db_username
DATABASE_PASSWORD=your_db_password
```

> The app uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created/updated automatically on startup.

### 2. Build & Run

```bash
./mvnw clean install
./mvnw spring-boot:run
```

Or on Windows:

```cmd
mvnw.cmd spring-boot:run
```

### 3. Access Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

---

## Security Configuration Highlights

- **Stateless sessions** — no `HttpSession` is created
- **CSRF disabled** — not needed for stateless JWT APIs
- **CORS** — allows all origins/methods/headers (configure for production)
- **BCrypt** password hashing
- **Custom `AuthenticationEntryPoint`** — returns structured JSON on `401`
- **Custom `AccessDeniedHandler`** — returns structured JSON on `403`
- **JwtTokenValidatorFilter** runs before `BasicAuthenticationFilter` on every request

---
