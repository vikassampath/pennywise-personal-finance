# PennyWise - Secure Personal Finance Platform.

[![Java](https://img.shields.io/badge/Java-25-orange)](#technology-stack)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen)](#technology-stack)
[![React](https://img.shields.io/badge/React-19-blue)](#technology-stack)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18.7-blue)](#technology-stack)
[![License](https://img.shields.io/badge/license-not%20specified-lightgrey)](#license)

PennyWise is a secure, multi-user personal finance platform built as a modular monolith. It
helps users track income and expenses, manage budgets, save toward goals, schedule recurring
transactions, analyze financial trends, and export financial reports.

The implementation is complete through **Phase 9**, with public deployment as Phase 10 pending.

## Overall Progress

**Overall project progress: 9/10 phases - 90%**

```text
[█████████░] 90%
```

- [x] Phase 1 - Project Foundation and Setup
- [x] Phase 2 - Authentication and JWT Security
- [x] Phase 3 - Transactions and Categories
- [x] Phase 4 - Dashboard and Financial Calculations
- [x] Phase 5 - Budgets and Spending Alerts
- [x] Phase 6 - Savings Goals and Recurring Transactions
- [x] Phase 7 - Advanced Analytics and Financial Reports
- [x] Phase 8 - Testing and Security Hardening
- [x] Phase 9 - Docker and CI/CD
- [ ] Phase 10 - Deployment and Portfolio Presentation

## Features

### Authentication and Security

- Custom registration and login
- Argon2id password hashing
- RS256 access JWTs with issuer and audience validation
- Rotating opaque refresh tokens stored only as SHA-256 hashes
- Refresh reuse detection and token-family revocation
- Secure HttpOnly refresh cookies
- CSRF protection for state-changing cookie-authenticated requests
- Ownership checks for all user financial resources
- Instance-local authentication rate limiting

### Finance Management

- Income and expense transactions
- User-owned income and expense categories
- Pagination, filtering, sorting, and date ranges
- Monthly and category budgets
- 80% warning and 100% exceeded budget alerts
- Dashboard totals, trends, and recent activity

### Savings and Recurring Transactions

- Savings goals with active, paused, completed, and archived states
- Atomic add/withdraw contribution ledger
- Pessimistic locking for contribution updates
- Reopening a completed goal after withdrawal
- Daily, weekly, monthly, and yearly recurring definitions
- Interval and month-end-aware scheduling
- Catch-up processing and unique occurrence prevention

### Advanced Analytics and Reports

- Financial summaries and savings rates
- Daily, weekly, monthly, and yearly cash flow
- Category spending totals and percentages
- Period comparison calculations
- Budget and savings performance
- Monthly, annual, expense, income, budget, and savings reports
- UTF-8 CSV exports with formula-injection protection
- Bounded 200-row transaction CSV export

## Technology Stack

| Area | Technology |
| --- | --- |
| Backend | Java 25, Spring Boot 4.1.2, Spring Security, Spring Data JPA |
| Database | PostgreSQL 18.7, Flyway |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS 4 |
| Frontend State | TanStack Query, React Hook Form, Zod |
| Charts | Recharts |
| Tests | JUnit 5, Mockito, Testcontainers, Vitest, React Testing Library, Playwright |
| Containers | Docker, Docker Compose, Nginx |
| CI | GitHub Actions |

## Architecture

```mermaid
flowchart LR
    Browser[React browser] --> Nginx[Nginx SPA and API proxy]
    Nginx --> Backend[Spring Boot modular monolith]
    Backend --> PostgreSQL[(PostgreSQL 18)]
    Backend --> JWT[RS256 JWT keys]
    Backend --> Flyway[Flyway migrations]
```

The backend is organized into modular packages such as authentication, user, category,
transaction, budget, savings, analytics, report, and notification. Financial values use
`BigDecimal` in Java and `NUMERIC(19,2)` in PostgreSQL.

## Project Structure

```text
.github/
  workflows/
backend/
  src/main/java/com/fintrack/
  src/main/resources/db/migration/
  src/test/java/com/fintrack/
  Dockerfile
frontend/
  src/modules/
  e2e/
  Dockerfile
  nginx.conf
docs/
infra/
  compose.yaml
  compose.full.yaml
```

## API Overview

Authentication:

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/me`
- `GET /api/v1/auth/csrf`

Core resources:

- `/api/v1/categories`
- `/api/v1/transactions`
- `/api/v1/budgets`
- `/api/v1/budget-alerts`
- `/api/v1/savings-goals`
- `/api/v1/recurring-transactions`

Analytics and reports:

- `/api/v1/analytics/financial-summary`
- `/api/v1/analytics/cash-flow`
- `/api/v1/analytics/category-spending`
- `/api/v1/analytics/period-comparison`
- `/api/v1/analytics/budget-performance`
- `/api/v1/analytics/savings-performance`
- `/api/v1/reports/monthly`
- `/api/v1/reports/annual`
- `/api/v1/reports/expenses`
- `/api/v1/reports/income`
- `/api/v1/reports/budgets`
- `/api/v1/reports/savings`
- `/api/v1/reports/export`

## Docker and Full-Stack Startup

Copy the placeholder environment file:

```powershell
Copy-Item .env.example .env
```

Replace only local placeholder values. RSA private/public key files belong under `.secrets/`
and must not be committed or copied into a Docker image.

Start PostgreSQL only:

```powershell
docker compose --env-file .env -f infra/compose.yaml up -d postgres
```

Start the full application:

```powershell
$env:APP_PORT="18081"
docker compose --env-file .env -f infra/compose.full.yaml up -d --build
```

Open `http://localhost:18081`.

Stop containers without deleting PostgreSQL data:

```powershell
docker compose --env-file .env -f infra/compose.full.yaml down
```

Do not run `docker compose down -v` or remove Docker volumes during normal development.

## Local Development

Backend:

```powershell
cd backend
$env:JAVA_HOME="C:\Users\vikas\.jdk\jdk-25"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd frontend
npm ci
npm run dev
```

## Testing

Backend:

```powershell
cd backend
.\mvnw.cmd clean verify
```

Frontend:

```powershell
cd frontend
npm ci
npm test
npm run test:e2e
npm run build
```

The Playwright configuration verifies critical container journeys, including login-page
loading, protected-route redirects, React Router fallbacks, and real registration through
the application API.

## Database and Flyway

The existing schema is managed by Flyway migrations V1 through V7. Migrations V1–V7 are
applied and not modified. The application uses `ddl-auto=validate`; schema changes must be
introduced by a new versioned migration.

## GitHub Actions

[.github/workflows/ci.yml](.github/workflows/ci.yml) defines backend, frontend, Playwright,
Docker build, npm audit, secret-pattern, and critical container image scan jobs.

The workflow is locally implemented and validated. Its first GitHub execution is pending
after repository push.

## Environment Configuration

Important variables include:

| Variable | Purpose |
| --- | --- |
| `POSTGRES_PASSWORD` | PostgreSQL application password |
| `POSTGRES_DB` | PostgreSQL database name |
| `POSTGRES_USER` | PostgreSQL application user |
| `APP_PORT` | Host port for the full application |
| `JWT_PRIVATE_KEY_PATH` | Runtime private RSA key path |
| `JWT_PUBLIC_KEY_PATH` | Runtime public RSA key path |
| `JWT_ISSUER` | Expected JWT issuer |
| `JWT_AUDIENCE` | Expected JWT audience |
| `FRONTEND_ORIGIN` | Trusted browser origin |
| `SECURE_COOKIES` | Secure refresh-cookie setting |

## Known Limitations

- GitHub Actions is configured but has not yet had its first GitHub-hosted run.
- Playwright currently covers five container acceptance journeys, not exhaustive browser coverage.
- Authentication rate limiting is instance-local and not distributed.
- Transaction CSV export is bounded to 200 rows.
- Public deployment has not been completed.
- No public hosting provider or deployment URL is configured.

## Future Roadmap

Phase 10 is reserved for deployment and portfolio presentation. It may cover public hosting,
production secrets, HTTPS, release automation, monitoring, and portfolio documentation.

## License

No license has been specified. Add a license before permitting reuse or redistribution.
