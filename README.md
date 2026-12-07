# Tharun Net Banking — Online Banking System

A full-stack educational net-banking application built with Java 17, Spring Boot 3, and vanilla JavaScript.

> **⚠️ Educational project — not affiliated with any real bank, and not production-hardened.** All transactions are simulated. MPIN verification is simulated. Do not use real banking credentials.

[![Java 17](https://img.shields.io/badge/Java-17-007396?logo=java)](https://adoptium.net/)
[![Spring Boot 3.3.2](https://img.shields.io/badge/Spring%20Boot-3.3.2-6DB33F?logo=spring-boot)](https://spring.io/projects/spring-boot)
[![MySQL 8](https://img.shields.io/badge/MySQL-8-00758F?logo=mysql)](https://www.mysql.com/)
[![H2](https://img.shields.io/badge/H2-Database-00689B?logo=h2database)](https://www.h2database.com/)
[![JWT jjwt](https://img.shields.io/badge/JWT-jjwt-011.5-blue)](https://github.com/jwtk/jjwt)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## Table of Contents

- [About](#about)
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Backend (Spring Boot API)](#backend-spring-boot-api)
  - [Frontend (Static HTML/JS)](#frontend-static-htmljs)
- [Environment Variables](#environment-variables)
- [API Reference](#api-reference)
- [Testing](#testing)
- [Security Notes](#security-notes)
- [Known Limitations](#known-limitations)
- [Code Quality](#code-quality)
- [Contributing](#contributing)
- [License](#license)

## About

Tharun Net Banking is an educational full-stack simulation of an online banking system. It demonstrates:

- Spring Boot 3 REST API development with layered architecture (Controller → Service → Repository)
- JWT-based authentication and authorization with BCrypt password hashing
- Spring Data JPA with MySQL 8 (and H2 for zero-config testing)
- Frontend-to-backend integration using vanilla JavaScript Fetch API
- Account ownership verification on every operation (IDOR prevention)
- Synchronized transaction locking for transfer safety in a single-instance demo

All banking operations (registration, login, fund transfers, deposits, statements, payee management) are simulated end-to-end.

## Tech Stack

| Layer | Technology | Version | Notes |
|-------|-----------|---------|-------|
| Backend | Java | 17 | JDK 17 |
| Backend Framework | Spring Boot | 3.3.2 | Web, Data JPA, Security, Validation |
| Authentication | JWT | jjjwt 0.11.5 | HS256 signing, 30-minute expiry |
| Password Hashing | BCrypt | cost 12 | Never stores plaintext passwords |
| Database (Primary) | MySQL | 8 | Via `spring.datasource` |
| Database (Testing) | H2 | 2.x | File-based, zero-config profile |
| Build Tool | Maven | — | `pom.xml` |
| Frontend | HTML5 / CSS3 / Vanilla JS | — | No build step, no framework |
| Token Storage | sessionStorage | — | Client-side JWT storage |

## Features

- **Registration** — auto-generated Customer ID (`TBN` + 9 digits) and 15-digit savings account number; initial deposit optional
- **Secure login** — BCrypt password hashing, JWT session token, account lockout after 5 failed attempts
- **Dashboard** — live account balances and summary
- **Add Funds** — simulated top-up via UPI, debit card, net banking, or cash deposit (no real gateway)
- **Fund Transfer** — NEFT / IMPS / Self Transfer with a review step and simulated MPIN confirmation
- **Transaction Statement** — full per-account history with running balance
- **Payee / Beneficiary Management** — add, list, and delete saved payees; payee-based transfers auto-fill account details
- **Ownership checks** — every account/transaction endpoint verifies the resource belongs to the authenticated user (IDOR prevention)
- **Concurrency-safe transfers** — synchronized locking on account pairs prevents double-spend races in single-instance use

## Project Structure

```
Net-Banking-System-main/
├── backend/                          Spring Boot API (Java)
│   └── src/main/java/com/bank/app/
│       ├── OnlineBankingApplication.java   # Spring Boot entry point
│       ├── entity/                         # JPA entities
│       │   ├── User.java
│       │   ├── Account.java
│       │   ├── Transaction.java
│       │   └── Beneficiary.java
│       ├── repository/                     # Spring Data JPA repositories
│       │   ├── UserRepository.java
│       │   ├── AccountRepository.java
│       │   ├── TransactionRepository.java
│       │   └── BeneficiaryRepository.java
│       ├── service/                        # Business logic layer
│       │   ├── AuthService.java            # Registration, login, lockout
│       │   ├── AccountService.java         # Account ops, ownership verification
│       │   ├── TransactionService.java     # Transfers, deposits, statements
│       │   └── BeneficiaryService.java     # Payee management
│       ├── controller/                     # REST controllers
│       │   ├── AuthController.java         # /api/auth/*
│       │   ├── AccountController.java      # /api/accounts/*
│       │   ├── TransactionController.java  # /api/transactions/*
│       │   └── BeneficiaryController.java  # /api/beneficiaries/*
│       ├── dto/                            # Request/Response DTOs
│       │   ├── ApiResponse.java
│       │   ├── RegisterRequest.java
│       │   ├── LoginRequest.java
│       │   ├── TransferRequest.java
│       │   ├── DepositRequest.java
│       │   └── BeneficiaryRequest.java
│       ├── security/                       # JWT security
│       │   ├── JwtUtil.java                # Token generation/validation
│       │   └── JwtAuthFilter.java          # JWT validation filter
│       └── config/                         # Spring configuration
│           ├── SecurityConfig.java         # Filter chain, CORS
│           └── GlobalExceptionHandler.java # REST error handling
│   ├── src/main/resources/
│   │   ├── application-h2.properties       # H2 profile (dev/testing)
│   │   ├── application-mysql.properties    # MySQL profile
│   │   ├── data.sql                        # Seed data
│   │   └── schema.sql                      # JPA schema hints
│   └── src/test/java/com/bank/app/         # Unit tests (25 tests, all passing)
│       ├── AuthServiceTest.java
│       ├── AccountServiceTest.java
│       ├── TransactionServiceTest.java
│       ├── BeneficiaryServiceTest.java
│       └── security/JwtUtilTest.java
├── frontend/                          # Static HTML/CSS/JS client
│   ├── index.html                      # Landing page
│   ├── pages/
│   │   ├── login.html
│   │   ├── register.html
│   │   ├── dashboard.html
│   │   ├── transfer.html
│   │   ├── add-funds.html
│   │   ├── statement.html
│   │   └── beneficiaries.html
│   ├── css/style.css                   # All styling (CSS custom properties)
│   └── js/api.js                       # Fetch wrapper + auth helpers
├── sql/schema.sql                      # Standalone MySQL schema (optional)
├── .env.example                        # Environment variable template
├── .gitignore                          # Excludes target/, .env, application.properties
├── LICENSE                             # MIT License
└── README.md                           # This file
```

## Getting Started

### Backend (Spring Boot API)

The backend requires Java 17 and Maven.

#### Option A — MySQL (recommended)

1. Install MySQL 8 and create the database:

   ```sql
   CREATE DATABASE bankdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Copy `.env.example` to `.env` and fill in your values:

   ```bash
   cp .env.example .env
   ```

   Edit `.env` with your MySQL username/password and a strong random JWT secret:

   ```
   DB_USERNAME=your_mysql_user
   DB_PASSWORD=your_mysql_password
   JWT_SECRET=$(openssl rand -hex 32)
   ```

3. Run from the `backend/` directory:

   ```bash
   cd backend
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

   The API is live at `http://localhost:8081`.

#### Option B — H2 (instant, no install)

For zero-config testing with a file-based H2 database:

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

- H2 console: `http://localhost:8081/h2-console`
- JDBC URL: `jdbc:h2:file:./data/bankdb`
- Data persists between server restarts (file-based)

### Frontend (Static HTML/JS)

The frontend is pure static files — no build step or framework required.

```bash
cd frontend
python3 -m http.server 5500
```

Then open `http://localhost:5500` in your browser. Any static file server works (VS Code Live Server, `npx serve`, nginx, etc.). Don't open HTML files directly via `file://` — `fetch()` calls to the API work more reliably when served over `http://`.

`js/api.js` points at `http://localhost:8081/api` by default. Change `API_BASE` if your backend runs elsewhere.

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | `root` |
| `JWT_SECRET` | Secret for signing JWT tokens | *(required — generate with `openssl rand -hex 32`)* |
| `JWT_EXPIRATION_MS` | Token expiry in milliseconds | `1800000` (30 min) |
| `SERVER_PORT` | Backend server port | `8081` |

**Never commit actual `.env` values.** The `.gitignore` already excludes `.env`, `*.env`, and `application.properties`. Use `.env.example` as the template for contributors.

## API Reference

All authenticated endpoints require `Authorization: Bearer <token>`. Base URL: `http://localhost:8081/api`.

### Authentication

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/api/auth/register` | No | Create user + first savings account |
| POST | `/api/auth/login` | No | Returns JWT token |

### Accounts

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/api/accounts/me` | Yes | Logged-in user's profile |
| GET | `/api/accounts` | Yes | List user's accounts + balances |

### Transactions

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| POST | `/api/transactions/transfer` | Yes | Move funds between accounts (MPIN required) |
| POST | `/api/transactions/deposit` | Yes | Add funds from external source (simulated) |
| GET | `/api/transactions/statement/{accountNumber}` | Yes | Transaction history for an account |

### Beneficiaries (Payees)

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/api/beneficiaries` | Yes | List saved payees |
| POST | `/api/beneficiaries` | Yes | Add a new payee |
| DELETE | `/api/beneficiaries/{id}` | Yes | Delete a saved payee |

All responses follow the `ApiResponse` wrapper:

```json
{
  "success": true,
  "message": "Operation completed",
  "data": { ... }
}
```

## Testing

Backend unit tests cover the core service layer. Run them with:

```bash
cd backend
mvn test
```

**Test results — 25 tests, 0 failures, 0 errors:**

| Test Class | Tests | Result |
|------------|-------|--------|
| `AuthServiceTest` | 5 | ✅ Pass |
| `AccountServiceTest` | 5 | ✅ Pass |
| `TransactionServiceTest` | 4 | ✅ Pass |
| `BeneficiaryServiceTest` | 6 | ✅ Pass |
| `JwtUtilTest` | 5 | ✅ Pass |
| **Total** | **25** | **✅ All passing** |

**Coverage areas:**
- User registration (success, duplicate username/email/mobile)
- Login (success, invalid password, locked account after 5 failures)
- Account ownership verification, account listing
- Fund transfers (same-account rejection, limit enforcement, sufficient-balance success)
- Deposits (valid amount, limit enforcement)
- Beneficiary CRUD (list, add, add non-existent account, delete, delete not found, delete not owned)
- JWT token generation, extraction, validation, expiration

Frontend testing is manual — open `http://localhost:5500` and exercise registration → login → dashboard → add funds → transfer → statement → payees flow.

## Security Notes

This is an **educational simulation**, not a production banking system. Read these notes before treating anything here as production-ready:

- **Passwords** are BCrypt-hashed (cost 12); never stored or logged in plaintext.
- **JWT** is HS256-signed, expires in 30 minutes, and is validated on every request.
- **Ownership checks** run on every account/transaction endpoint — a user cannot read or move another user's money by guessing an account number (IDOR prevention).
- **Fund transfers** are wrapped in `@Transactional` with synchronized locking on account pairs to prevent double-spend races in this single-instance demo. A real multi-node deployment should use `SELECT ... FOR UPDATE` / DB-level pessimistic locking.
- **MPIN** on the transfer screen is **simulated for UX realism only** — it is not stored or verified server-side. A real system would hash and verify it, plus add OTP/2FA for threshold amounts.
- **Token storage** uses `sessionStorage` (vulnerable to XSS). HttpOnly cookies would be more secure in production.
- **CORS** allows all origins (`*`) for local convenience. Lock this down to your actual frontend origin before deploying.
- **Secrets** (JWT secret, DB credentials) must come from environment variables, never committed to version control.

## Known Limitations

| Area | Limitation | Status |
|------|-----------|--------|
| Locking | `String.intern()` used for synchronized locking — functional but not ideal for production | Documented |
| Daily transfer limit | Enforced per-transaction, not aggregated across a day | Documented |
| Beneficiary cooling period | Comment mentions cooling period; status is always "ACTIVE" | Documented |
| MPIN | Simulated only — no actual verification | Documented |
| Reference numbers | Timestamp + random suffix (collision possible at extreme volume) | Documented |
| No `toString()`/`equals()`/`hashCode()` | Entities lack these methods | Minor |

None of these affect the application's expected behavior as an educational demo.

## Code Quality

- Layered architecture: Controller → Service → Repository with clear separation of concerns
- RESTful endpoint design with consistent naming
- DTO pattern with Jakarta Bean Validation annotations
- Global exception handler returning consistent `ApiResponse` error format
- JSDoc documentation on all frontend API methods matching Java documentation patterns
- Semantic HTML5 with ARIA attributes and keyboard navigation (skip links, `role="dialog"`, `aria-live`)
- 25 passing unit tests covering auth, accounts, transactions, beneficiaries, and JWT

## Contributing

Contributions are welcome! This is an educational project, so please:

1. Keep changes minimal and focused — don't introduce new technologies
2. Preserve existing functionality and security practices
3. Add or update tests for any behavior change
4. Update the README if you change setup, API, or features
5. Follow the existing code style and documentation conventions

Please open an issue first to discuss proposed changes.

## License

MIT License. See [LICENSE](LICENSE) for details.

---

*Tharun Net Banking — an educational full-stack Java project. Not affiliated with any real bank.*