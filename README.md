# PennyWise — Secure Personal Finance Platform

Repository: https://github.com/vikassampath/pennywise-personal-finance

## Project Overview

PennyWise is a secure, multi-user personal finance platform built as a modular monolith.
The implemented application lets authenticated users record income and expenses, organize
transactions with categories, view financial summaries and charts, and manage monthly budgets.

The project is under active development. It currently covers Phases 1–5 and is not production-ready.

## Key Features

- Custom registration and login
- RS256 access tokens and rotating opaque refresh tokens
- Argon2id password hashing
- User-owned categories and transactions
- Transaction pagination, filtering, search, and sorting
- Monthly dashboard summaries and six-month trends
- Income-versus-expense and expense-category charts
- Overall and category monthly budgets
- 80% warning and 100% exceeded budget alerts
- Protected frontend routes and in-memory access-token state

## Technology Stack

### Backend

- Java 25
- Spring Boot 4.1.2
- Spring Security
- Spring Data JPA and Hibernate
- PostgreSQL 18
- Maven
- Flyway
- Nimbus JOSE JWT
- Argon2id
- JUnit 5 and Mockito

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS 4
- React Router
- TanStack Query
- Axios
- React Hook Form
- Zod
- Recharts
- Lucide React
- Vitest

Testing libraries include Spring Boot Test and Testcontainers dependencies. React Testing
Library is installed; the service-level Vitest suite is configured.

### Infrastructure

- Docker and Docker Compose
- PostgreSQL 18.7

GitHub Actions is not currently configured in the repository.

## Architecture Overview

The backend follows a modular monolith structure:

```text
React UI
  -> Axios API client
  -> Spring Security / JWT
  -> REST controllers
  -> application services
  -> Spring Data repositories
  -> PostgreSQL
```

Backend ownership is derived from the authenticated JWT subject. Controllers and services
reject or hide records owned by another user. Financial values use `BigDecimal` and
`NUMERIC(19,2)`.

## Project Structure

```text
.github/
backend/
  src/main/java/com/fintrack/
  src/main/resources/db/migration/
  src/test/
docs/
frontend/
  src/modules/
infra/
```

## Development Progress

Overall Progress: 5/10 phases completed — 50%

[█████░░░░░] 50%

| Phase | Name | Status |
|---|---|---|
| 1 | Project Foundation and Setup | Complete |
| 2 | Authentication and JWT Security | Complete |
| 3 | Transactions and Categories | Complete |
| 4 | Dashboard and Financial Calculations | Complete |
| 5 | Budgets and Spending Alerts | Complete |
| 6 | Savings Goals and Recurring Transactions | Upcoming |
| 7 | Advanced Analytics and Financial Reports | Planned |
| 8 | Testing and Security Hardening | Planned |
| 9 | Docker and CI/CD | Planned |
| 10 | Deployment and Portfolio Presentation | Planned |

- [x] Phase 1 — Project Foundation and Setup
- [x] Phase 2 — Authentication and JWT Security
- [x] Phase 3 — Transactions and Categories
- [x] Phase 4 — Dashboard and Financial Calculations
- [x] Phase 5 — Budgets and Spending Alerts
- [ ] Phase 6 — Savings Goals and Recurring Transactions
- [ ] Phase 7 — Advanced Analytics and Financial Reports
- [ ] Phase 8 — Testing and Security Hardening
- [ ] Phase 9 — Docker and CI/CD
- [ ] Phase 10 — Deployment and Portfolio Presentation

### Phase descriptions

- **Phase 1:** Java, React, PostgreSQL, Docker, Maven, Flyway, health, and project structure.
- **Phase 2:** Registration, login, Argon2id, RS256 JWTs, refresh rotation, logout, CSRF, and protected routes.
- **Phase 3:** Income/expense categories and owned transaction CRUD with filters and pagination.
- **Phase 4:** Monthly summary cards, recent transactions, trends, and expense charts.
- **Phase 5:** Overall/category budgets, utilization, 80% warnings, exceeded alerts, and read state.
- **Phase 6:** Not yet implemented: savings goals and recurring transactions.
- **Phase 7:** Not yet implemented: advanced analytics and reports.
- **Phase 8:** Planned test expansion and security hardening.
- **Phase 9:** Planned CI/CD and Docker workflow completion.
- **Phase 10:** Planned deployment and portfolio presentation.

## Completed Features

### Phase 1

- Spring Boot 4.1.2 backend
- Java 25 project configuration
- React, TypeScript, Vite, and Tailwind CSS frontend
- PostgreSQL 18 Docker Compose setup
- Flyway migrations
- Public health endpoint

### Phase 2

- Registration and login
- RS256-signed access JWTs
- Argon2id password hashes
- Rotating opaque refresh-token cookies
- Refresh reuse detection
- Logout and logout-all
- Cookie CSRF protection
- Protected React routes
- Access tokens stored in memory only

### Phase 3

- Category creation, update, and safe deactivation
- Transaction create, read, update, and delete
- Positive BigDecimal amounts
- Category ownership and type validation
- Pagination, search, date range, category, and transaction-type filters

### Phase 4

- Monthly income and expense totals
- Net cash flow and savings-rate calculations
- Net balance label for recorded transactions
- Recent transactions
- Six-month trend data
- Expense category breakdown
- Recharts dashboard visualizations

### Phase 5

- Overall monthly budgets
- Expense-category budgets
- Utilization and remaining amounts
- Warning at 80% and exceeded state at 100%
- Persistent budget alerts
- Alert listing and mark-as-read
- Automatic budget evaluation after expense transaction changes

## API Overview

Authentication:

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `POST /api/v1/auth/logout-all`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/csrf`

Categories and transactions:

- `/api/v1/categories`
- `/api/v1/transactions`

Dashboard and analytics:

- `GET /api/v1/dashboard/summary`
- `GET /api/v1/dashboard/recent-transactions`
- `GET /api/v1/analytics/monthly-trend`
- `GET /api/v1/analytics/expense-breakdown`
- `GET /api/v1/analytics/income-expense`

Budgets and alerts:

- `/api/v1/budgets`
- `/api/v1/budgets/summary`
- `/api/v1/budget-alerts`
- `PATCH /api/v1/budget-alerts/{id}/read`

## Database and Migrations

PostgreSQL is the application database. Flyway migrations are stored in
`backend/src/main/resources/db/migration`.

- V1: Core finance schema
- V2: Authentication fields
- V3: Normalized email support
- V4: Category UI metadata
- V5: Budget alerts

V1–V5 are applied migrations and are not edited.

## Security Features

- Argon2id password hashing
- RS256 access JWT signing with external RSA key material
- SHA-256-hashed opaque refresh tokens
- Refresh-token rotation and family reuse detection
- HttpOnly refresh cookies
- Configurable Secure and SameSite cookie settings
- Cookie CSRF protection
- Explicit configured CORS origin
- Authenticated JWT subject used for ownership
- User-owned repository lookups
- Composite category ownership enforcement
- No access or refresh token storage in browser local/session storage

RSA private keys and the `.env` file are ignored by Git.

## Prerequisites

- Java 25
- Maven 3.9+
- Node.js 22+
- Docker Desktop or Docker Engine with Compose
- PostgreSQL 18.7 through Docker Compose, or another compatible PostgreSQL instance

## Environment Configuration

Copy `.env.example` to `.env` and replace placeholders locally.

```dotenv
POSTGRES_PASSWORD=replace-with-a-local-development-password
POSTGRES_PORT=5432
JWT_PRIVATE_KEY_PATH=../.secrets/jwt-private.pem
JWT_PUBLIC_KEY_PATH=../.secrets/jwt-public.pem
JWT_ISSUER=http://localhost:8080
JWT_AUDIENCE=finance-api
FRONTEND_ORIGIN=http://localhost:5173
SECURE_COOKIES=false
REFRESH_COOKIE_SAME_SITE=Lax
```

Never commit `.env`, `.secrets/`, private RSA keys, or real database credentials.

## Running the Application Locally

The backend is configured for port `8080`; port `18080` may be used if port 8080 is occupied.
The Vite frontend runs on port `5173`.

Start PostgreSQL:

```powershell
docker compose --env-file .env -f infra/compose.yaml up -d postgres
docker compose --env-file .env -f infra/compose.yaml ps
```

Generate local RSA keys:

```powershell
cd backend
$env:JAVA_HOME="C:\Users\vikas\.jdk\jdk-25"
.\mvnw.cmd compile
& "$env:JAVA_HOME\bin\java.exe" -cp target\classes com.fintrack.security.KeyMaterialGenerator ..\.secrets
```

Start the backend:

```powershell
cd backend
$env:DB_URL="jdbc:postgresql://localhost:5432/finance_db?TimeZone=UTC"
$env:DB_USERNAME="finance_app"
$env:DB_PASSWORD="<local-placeholder>"
$env:JWT_PRIVATE_KEY_PATH="..\.secrets\jwt-private.pem"
$env:JWT_PUBLIC_KEY_PATH="..\.secrets\jwt-public.pem"
.\mvnw.cmd spring-boot:run
```

Start the frontend:

```powershell
cd frontend
npm install
npm run dev
```

## Running Backend Tests

```powershell
cd backend
$env:DB_URL="jdbc:postgresql://localhost:5432/finance_db?TimeZone=UTC"
$env:DB_USERNAME="finance_app"
$env:DB_PASSWORD="<local-placeholder>"
$env:JWT_PRIVATE_KEY_PATH="..\.secrets\jwt-private.pem"
$env:JWT_PUBLIC_KEY_PATH="..\.secrets\jwt-public.pem"
.\mvnw.cmd clean verify
```

## Running Frontend Tests

```powershell
cd frontend
npm test
npm run build
```

## Docker Setup

The Compose configuration starts PostgreSQL 18.7 with a persistent named volume and health check.

```powershell
docker compose --env-file .env -f infra/compose.yaml up -d postgres
docker compose --env-file .env -f infra/compose.yaml ps
```

## Roadmap

Phases 1–5 are implemented. Phase 6 is the next development target and will cover savings
goals and recurring transactions. Advanced analytics, reports, security hardening, CI/CD,
and deployment remain future work.

## Current Limitations

- Savings goals are not implemented.
- Recurring transactions are not implemented.
- Advanced analytics reports are not implemented.
- GitHub Actions is not configured.
- Browser Playwright coverage is not configured.
- The application is not described as production-ready.
- The Vite build currently includes a large-chunk advisory.

## Future Enhancements

- Savings goals and recurring contributions
- CSV and PDF reports
- Advanced analytics
- Broader automated browser testing
- GitHub Actions CI/CD
- Deployment automation
- Production secret-management configuration

## Contributing

Contributions should preserve the modular-monolith architecture, ownership-aware queries,
Flyway migration rules, and existing authentication and financial calculation conventions.
Do not commit secrets or generated build output.

## License

No license file is currently included. Add a license before reusing or distributing the project.
