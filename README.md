# PennyWise - Secure Personal Finance Platform.

[![GitHub repository](https://img.shields.io/badge/GitHub-pennywise--personal--finance-181717?logo=github)](https://github.com/vikassampath/pennywise-personal-finance)
[![Java](https://img.shields.io/badge/Java-25-orange)](#technology-stack)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-brightgreen)](#technology-stack)
[![React](https://img.shields.io/badge/React-19-blue)](#technology-stack)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18.7-blue)](#technology-stack)
[![License](https://img.shields.io/badge/license-not%20specified-lightgrey)](#license)

PennyWise is a secure, multi-user personal finance platform built as a modular monolith. It
helps users track income and expenses, manage budgets, save toward goals, schedule recurring
transactions, analyze financial trends, and export financial reports.

Phases 1-9 are implemented. Phase 10 is **IN PROGRESS**: deployment preparation is complete,
but no hosting provider account is configured in this workspace, so public deployment and
live verification remain pending.

**Repository:** https://github.com/vikassampath/pennywise-personal-finance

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
- [ ] Phase 10 - Deployment and Portfolio Presentation (**IN PROGRESS**; provider access is
  not configured; public deployment and live verification pending)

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
| Backend | Java 25, Spring Boot 4.1.3, Spring Security, Spring Data JPA |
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

## Portfolio Summary

PennyWise is presented as a secure modular monolith: a React/TypeScript single-page
application served by unprivileged Nginx, reverse-proxying to a Java/Spring Boot API and
PostgreSQL. Flyway owns schema changes, while API and service layers enforce authenticated
user ownership. The architecture diagram above shows the runtime boundaries and integrations.

## Screenshots

Screenshots will be added after a production deployment is available. No production
screenshots or live URL are available yet.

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

### Production Compose Preparation

`infra/compose.production.yaml` layers production settings over the existing full-stack
Compose file. It requires Docker Compose 2.24.4 or later, enables secure refresh cookies,
sets the JWT issuer and trusted browser origin to the same canonical HTTPS origin, and
binds the frontend only to loopback. Terminate HTTPS at a managed ingress or reverse proxy
on the deployment host and forward requests to `127.0.0.1:8081` (or the configured
`APP_PORT`). Do not expose PostgreSQL publicly.

Deployment authentication is not configured in this workspace. To deploy manually:

1. Provision a Docker host with Docker Compose 2.24.4+, a DNS name, persistent storage, and
   an HTTPS ingress/reverse proxy. Terminate TLS there and route the public hostname to the
   loopback-bound frontend port; do not publish that port directly to the internet.
2. Use the host/provider secret manager to inject `POSTGRES_PASSWORD` (a newly generated
   strong value) and create the RSA key files at `.secrets/jwt-private.pem` and
   `.secrets/jwt-public.pem` on the host. Restrict access to the deployment account. Never
   add these files or secret values to Git, the container image, or logs.
3. Set non-secret Compose values in the deployment environment: `POSTGRES_DB=finance_db`,
   `POSTGRES_USER=finance_app`, `APP_BASE_URL=https://<your-domain>`,
   `APP_PORT=8081`, and `JWT_AUDIENCE=finance-api`. Keep secret values in the provider's
   secret manager; if a protected env file is unavoidable, keep it outside the repository
   and restrict its filesystem permissions.
4. Check out the `main` branch on the host, then run from the repository root:

   ```powershell
   docker compose --env-file <protected-env-file> -f infra/compose.full.yaml -f infra/compose.production.yaml config --quiet
   docker compose --env-file <protected-env-file> -f infra/compose.full.yaml -f infra/compose.production.yaml up -d --build
   ```

   Replace `<protected-env-file>` with the path to the host-managed Compose environment
   file, or omit `--env-file` when the provider securely injects all required variables.
   Do not run `down -v`; preserve the named PostgreSQL volume and take provider-managed
   backups before upgrades.
5. Verify `https://<your-domain>/healthz` and
   `https://<your-domain>/api/v1/health`, then confirm PostgreSQL is healthy in
   `docker compose ps`. Exercise registration, login, refresh, and logout over HTTPS with
   a dedicated test account. Do not report the service as live until these checks pass.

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

### Phase 9 and Current Verification Results

These are the existing verification results documented in
[`docs/security-review.md`](docs/security-review.md), together with Phase 10 checks. Historical
Phase 9 results are labeled separately from the current local rerun.

| Check | Recorded result |
| --- | --- |
| Backend | Historical Phase 9 record: 31 passed. GitHub Actions run #7 backend verification passed with PostgreSQL, including the deterministic concurrent-savings fixture. Local Java 25 `mvnw.cmd clean verify`: 29 passed, 1 errored, 1 skipped because local PostgreSQL and Docker were unavailable. |
| Frontend unit/component | `npm ci` succeeded; all 15 Vitest/React Testing Library tests passed. |
| Frontend build/runtime | Production build passed; Vite home route returned HTTP 200. |
| Production npm dependencies | `npm audit --omit=dev`: zero vulnerabilities after Axios was upgraded to 1.23.0. |
| Browser acceptance | Historical Phase 9 record: 5 Chromium Playwright container tests passed. Run #7 verified stack health and passed all 5 Chromium Playwright tests. |
| Docker | GitHub Actions run #7 built both images, validated Compose, and passed critical-severity Trivy scans for both images. Run #5's Spring Boot and Tomcat findings were patched. Local image builds are unavailable because the Docker daemon is not running. |
| GitHub Actions | All five jobs in [run #7](https://github.com/vikassampath/pennywise-personal-finance/actions/runs/53157256180) passed: backend, frontend, security, Docker, and Playwright. See [GitHub Actions](https://github.com/vikassampath/pennywise-personal-finance/actions). |

## Database and Flyway

The existing schema is managed by Flyway migrations V1 through V7. Migrations V1–V7 are
applied and not modified. The application uses `ddl-auto=validate`; schema changes must be
introduced by a new versioned migration.

## GitHub Actions

[.github/workflows/ci.yml](.github/workflows/ci.yml) defines backend, frontend, Playwright,
Docker build, npm audit, secret-pattern, and critical container image scan jobs.

GitHub-hosted Actions has executed. Run #4 failed on the Axios advisory and non-executable
Maven wrapper; both are fixed. Run #5 found two critical backend image CVEs and failed
Playwright stack startup. Run #6 passed frontend, security, image build/scanning, Compose, and
all 5 Playwright container journeys; its backend job exposed a race-sensitive concurrent
savings test. Run #7 passed all five jobs after fixing that test setup. Phase 10 remains
in progress pending provider access, public deployment, and live verification. The run emitted
non-blocking GitHub Actions warnings about
`actions/setup-java@v4` deprecation and Node.js 20 action runtimes.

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

- Local Docker is unavailable; container builds and Playwright were verified in GitHub Actions instead.
- Playwright currently covers five container acceptance journeys, not exhaustive browser coverage.
- Authentication rate limiting is instance-local and not distributed.
- Transaction CSV export is bounded to 200 rows.
- The full backend verification requires a reachable PostgreSQL service; the local Docker daemon was unavailable during this rerun.
- Docker image builds and Playwright container journeys could not be run locally without the Docker daemon.
- Public deployment has not been completed.
- No public hosting provider or deployment URL is configured.

## 10-Phase Roadmap

1. **Foundation:** establish the Java/Spring Boot backend, React frontend, and project tooling.
2. **Authentication:** add registration, login, token security, CSRF, and account protections.
3. **Transactions and categories:** build ownership-aware income, expense, and category flows.
4. **Dashboard:** summarize user-scoped balances, activity, and financial periods.
5. **Budgets:** manage monthly limits and spending alerts.
6. **Savings and recurring transactions:** track goals, contribution history, and schedules.
7. **Analytics and reports:** provide financial summaries, comparisons, and exports.
8. **Testing and security hardening:** verify security controls, tests, and financial behavior.
9. **Docker and CI/CD:** containerize the application and configure automated workflows.
10. **Deployment and portfolio presentation:** deploy with managed secrets and HTTPS, verify
    production behavior, and publish portfolio documentation.

## Deployment

**Live application:** `https://<deployment-url>` (not deployed or verified yet).
**Repository:** https://github.com/vikassampath/pennywise-personal-finance

The repository also includes a separate Render portfolio-demo blueprint in `render.yaml`
and `deploy/render/`. It uses a temporary Free PostgreSQL database that expires after 30
days; it is not a durable production deployment and has not been deployed or verified. Use
synthetic data only.

The repository link and architecture summary above are the portfolio information currently
available. Replace the deployment placeholder and add screenshots only after a successful
production health, authentication, and database-connectivity check.

## License

No license has been specified. Add a license before permitting reuse or redistribution.
