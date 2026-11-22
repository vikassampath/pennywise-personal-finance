# Secure Personal Finance Platform - Project Specification

## 1. Project Overview

The Secure Personal Finance Platform is a secure, multi-user personal finance management application for recording and understanding day-to-day finances. It will support income and expense tracking, category management, monthly budgeting, savings goals, dashboards, spending analysis, and downloadable financial reports.

The platform will use a modular monolith architecture. It will expose REST APIs and separate backend modules by business capability while deploying and operating them as a single application.

### Objectives

- Provide secure, isolated financial records for every registered user.
- Record daily income and expenses with accurate decimal arithmetic.
- Organize transactions through user-owned categories.
- Create and monitor monthly budgets.
- Track progress toward savings goals.
- Present useful financial summaries and trends.
- Generate CSV and PDF reports.
- Protect credentials, sessions, and financial data by default.

### Product Defaults

| Setting | Default |
| --- | --- |
| Currency | INR |
| Time zone | Asia/Kolkata |
| Monetary precision | NUMERIC(19,2) and Java BigDecimal |

## 2. Functional Requirements

### FR-1 Authentication and Account Management

- Users can register with a unique email and password.
- Users can log in and receive a short-lived RS256-signed access token.
- Users can obtain a new access token through a securely stored, rotating opaque refresh token.
- Users can log out and revoke their refresh token family.
- Passwords must use Argon2id and must never be stored in plain text.
- Authentication and account endpoints must be resistant to credential enumeration.

### FR-2 Income and Expenses

- Users can create, read, update, and delete income and expense transactions.
- Transactions include amount, type, category, description, transaction date, and optional notes.
- Users cannot provide or alter another user's identity in financial requests.
- Transaction amounts must be positive and stored with two decimal places.
- Transaction queries must support pagination and date-range filtering.
- Income and expense totals must use BigDecimal arithmetic.

### FR-3 Categories

- Users can create custom income and expense categories.
- Categories require a unique name within the owning user and category type.
- A category can be soft-deactivated rather than deleted when referenced by historical records.
- Category deletion or deactivation must not change existing transaction history.
- Categories may be used only by their owning user.

### FR-4 Budgets

- Users can create monthly budgets, optionally for a specific category.
- Budgets support a month, currency, and limit amount.
- The system prevents duplicate budgets for the same user, month, and scope.
- Dashboard and analytics flows calculate spent versus remaining budget amounts.
- Overspent and near-limit states must be available to the UI.

### FR-5 Savings Goals

- Users can create and maintain savings goals.
- Goals include a target amount, current amount, target date, status, and description.
- Progress is calculated from target and current amounts using decimal arithmetic.
- Users can update or complete goals without exposing goals owned by other users.

### FR-6 Dashboard

- The dashboard summarizes monthly income, expenses, net savings, budget utilization, and savings progress.
- Data is scoped to the authenticated user and Asia/Kolkata reporting period.
- The dashboard supports transaction totals and recent activity.

### FR-7 Analytics

- The platform provides monthly income-versus-expense trends.
- The platform provides category-level monthly spending.
- The platform provides yearly summaries and category trends.
- Analytics use immutable, read-only calculations derived from transactions and budgets.

### FR-8 Reports

- Users can generate CSV reports for selected date ranges.
- Users can generate PDF reports for selected date ranges.
- Report exports include only the authenticated user's records.
- Report metadata identifies report type, currency, timezone, and period.

### FR-9 Notifications

- The platform provides in-app notification records for important finance events.
- Notification examples include budget threshold breaches and goal completion.
- Notification delivery must be best-effort and must not create a data-integrity dependency.

## 3. Non-Functional Requirements

- **Security:** Authentication, authorization, encryption, and tenant isolation are mandatory.
- **Availability:** Local and deployed services should start reliably through Docker Compose.
- **Performance:** API responses should use indexed, paginated queries and avoid N+1 access.
- **Scalability:** The modular monolith must preserve module boundaries for possible future extraction.
- **Reliability:** Database migrations and financial transactions must be deterministic and auditable.
- **Maintainability:** Modules must follow Controller -> Service -> Repository -> Database.
- **Testability:** Business rules and ownership checks must be independently testable.
- **Privacy:** One user must never read or mutate another user's financial data.
- **Currency:** Monetary calculations use BigDecimal; storage uses NUMERIC(19,2).
- **Time:** Transaction dates and reporting periods use Asia/Kolkata unless explicitly specified.
- **Observability:** Spring Boot Actuator provides health and application metadata without leaking secrets.
- **API quality:** Stable DTO contracts, validation, consistent errors, and no JPA entity exposure.
- **Deployment:** PostgreSQL and application dependencies are containerized for local development.

## 4. Complete Technology Stack

### Backend

- Java 25 LTS
- Spring Boot 4.1.2
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL 18
- Maven
- Flyway
- Bean Validation
- Spring Boot Actuator
- JWT authentication using RSA keys
- Argon2id password hashing
- JUnit 5, Mockito, Spring Boot Test, and Testcontainers

### Frontend

- React
- TypeScript
- Vite
- Tailwind CSS 4
- shadcn/ui
- React Router
- TanStack Query
- Axios
- React Hook Form
- Zod
- Recharts
- Lucide React
- Vitest
- React Testing Library
- Playwright

### Infrastructure

- Docker
- Docker Compose
- GitHub Actions
- PDF and CSV report generation libraries selected during implementation

## 5. System Architecture

The backend is a modular monolith organized by business domain. Modules communicate through package-visible application services or well-defined interfaces rather than through HTTP calls inside the process.

```text
React / TypeScript UI
        |
        | HTTPS REST + HttpOnly refresh cookie
        v
Spring Security / JWT Filter
        |
        v
Controllers (DTO input/output)
        |
        v
Application Services (rules and ownership)
        |
        v
Repositories (Spring Data JPA)
        |
        v
PostgreSQL 18
```

### Backend Modules

| Module | Responsibility |
| --- | --- |
| auth | Registration, login, access and refresh token flows, logout, revocation |
| user | Authenticated user profile and account state |
| category | User-owned category definitions and validation |
| transaction | Income and expense persistence and filtering |
| budget | Monthly budget definitions and utilization |
| savings | Savings goals and progress |
| analytics | Dashboard and period-based read calculations |
| report | CSV and PDF report generation |
| notification | In-app notification records and event handling |
| common | Shared DTO conventions, validation, exceptions, and security helpers |

### Frontend Modules

| Module | Responsibility |
| --- | --- |
| authentication | Registration, login, session recovery, and logout |
| dashboard | Summary cards, budget and savings overview |
| transactions | Income and expense list and editor |
| categories | Category list and management |
| budgets | Monthly budget management |
| savings | Savings goal management |
| analytics | Charts and period analysis |
| reports | Report filters and exports |
| settings | Profile and security settings |

## 6. Database Schema

All table primary keys are UUID values. Every financial table contains a user_id foreign key and enforces ownership through application queries and database constraints.

### app_users

- id: UUID primary key.
- email: unique, normalized login identifier.
- password_hash: Argon2id encoded password hash.
- full_name: display name.
- status: account status.
- created_at and updated_at timestamps.
- Unique email constraint.

### categories

- id: UUID primary key.
- user_id: foreign key to app_users.
- name: category display name.
- type: INCOME or EXPENSE.
- active: whether the category is available for new transactions.
- created_at and updated_at timestamps.
- Unique constraint on (user_id, type, lower(name)).
- Composite primary relationship supports category and owner validation.

### transactions

- id: UUID primary key.
- user_id: foreign key to app_users.
- category_id: category foreign key.
- type: INCOME or EXPENSE.
- amount: NUMERIC(19,2), positive by check constraint.
- description: required transaction description.
- notes: optional details.
- transaction_date: transaction date in the application reporting context.
- created_at and updated_at timestamps.
- Composite foreign key (category_id, user_id) references categories(id, user_id).
- Check constraint ensures category and transaction types are compatible.

### budgets

- id: UUID primary key.
- user_id: foreign key to app_users.
- category_id: nullable category foreign key for category budgets.
- month: first day of the budget month.
- amount_limit: NUMERIC(19,2), positive.
- currency: currency code, INR by default.
- created_at and updated_at timestamps.
- Composite foreign key links category and user ownership.
- Unique constraint on (user_id, month, category_id) for category budgets; database design must also prevent a duplicate overall budget for the same user and month.

### refresh_tokens

- id: UUID primary key.
- user_id: foreign key to app_users.
- token_hash: SHA-256 or stronger cryptographic hash of the opaque token.
- family_id: UUID linking rotated generations.
- expires_at: token expiry timestamp.
- revoked_at: nullable revocation timestamp.
- replaced_by_token_id: nullable link or foreign key to the replacement token.
- created_at and updated_at timestamps.
- Unique token_hash constraint.
- Indexes on user_id, family_id, expiry, and revoked state.

### savings_goals

- id: UUID primary key.
- user_id: foreign key to app_users.
- name: goal name.
- target_amount: NUMERIC(19,2), positive.
- current_amount: NUMERIC(19,2), non-negative.
- target_date: nullable target date.
- status: ACTIVE or COMPLETED.
- created_at and updated_at timestamps.
- Check constraint current_amount <= target_amount or explicit contribution rules.

## 7. Entity Relationships

- An app user owns zero or more categories, transactions, budgets, refresh tokens, and savings goals.
- A category belongs to one app user and can be referenced by zero or more transactions.
- A transaction belongs to one app user and optionally must reference a category owned by that same user.
- A budget belongs to one app user and can reference a category owned by that same user.
- A refresh token belongs to one app user and is part of a token family.
- A savings goal belongs to one app user.
- Composite foreign keys ensure user-owned relationships cannot cross ownership boundaries.

```mermaid
erDiagram
    APP_USERS ||--o{ CATEGORIES : owns
    APP_USERS ||--o{ TRANSACTIONS : owns
    APP_USERS ||--o{ BUDGETS : owns
    APP_USERS ||--o{ REFRESH_TOKENS : owns
    APP_USERS ||--o{ SAVINGS_GOALS : owns
    CATEGORIES ||--o{ TRANSACTIONS : categorizes
    CATEGORIES o|--o{ BUDGETS : scopes

    APP_USERS {
        uuid id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }

    CATEGORIES {
        uuid id PK
        uuid user_id FK
        varchar name
        varchar type
        boolean active
        timestamptz created_at
        timestamptz updated_at
    }

    TRANSACTIONS {
        uuid id PK
        uuid user_id FK
        uuid category_id FK
        varchar type
        numeric amount
        varchar description
        text notes
        date transaction_date
        timestamptz created_at
        timestamptz updated_at
    }

    BUDGETS {
        uuid id PK
        uuid user_id FK
        uuid category_id FK
        date month
        numeric amount_limit
        varchar currency
        timestamptz created_at
        timestamptz updated_at
    }

    REFRESH_TOKENS {
        uuid id PK
        uuid user_id FK
        varchar token_hash UK
        uuid family_id
        timestamptz expires_at
        timestamptz revoked_at
        uuid replaced_by_token_id
        timestamptz created_at
        timestamptz updated_at
    }

    SAVINGS_GOALS {
        uuid id PK
        uuid user_id FK
        varchar name
        numeric target_amount
        numeric current_amount
        date target_date
        varchar status
        timestamptz created_at
        timestamptz updated_at
    }
```

## 8. JWT Authentication Architecture and Flow

### Key and Token Model

- A short-lived access token is signed with RS256 by a private key held only on the backend.
- The public key or public-key set verifies access tokens.
- Access tokens contain a stable user subject and required authorization claims, but not mutable financial data.
- Refresh tokens are cryptographically random opaque values.
- PostgreSQL stores only a cryptographic hash of each refresh token, never the raw value.
- Private keys, database credentials, and JWT secrets must come from environment variables or secret stores.

### Registration and Login

1. The client submits credentials through the registration or login endpoint.
2. Registration validates the email and password and stores an Argon2id password hash.
3. Login verifies the password with Argon2id using constant-time credentials handling.
4. A short-lived RS256 access token is issued.
5. An opaque refresh token is generated, hashed, stored with expiry and family ID, and placed in a secure HttpOnly cookie.
6. The access token is returned to the frontend as application session state; it must not be persisted in localStorage.

### API Request Flow

1. The frontend sends the access token using the Authorization bearer header.
2. Spring Security validates signature, issuer, audience, expiry, and principal.
3. The authenticated principal supplies the user identity.
4. Business services and repository queries require that user ID.
5. Frontend-provided user IDs are ignored or rejected.

### Refresh and Rotation

1. The client sends the HttpOnly refresh-token cookie to the refresh endpoint.
2. The server hashes the presented value and looks up its stored hash.
3. If the token is valid and unexpired, a new refresh token is issued in the same family.
4. The old row is marked revoked and linked to the replacement.
5. A new access token is issued.

### Reuse Detection

- If a revoked refresh token is presented again, the server treats this as family reuse.
- The entire refresh-token family is revoked.
- The user must authenticate again.
- Replay attempts and anomalous sessions are logged without exposing token values.

### Logout

- Logout revokes the presented refresh-token family or individual session family.
- The refresh cookie is expired with secure cookie attributes.
- Access-token revocation may be implemented through short expiry and revocation state only where operationally required.

## 9. REST API Endpoint Plan

All endpoints use JSON DTOs, except report downloads. IDs are UUIDs. Protected endpoints require a valid access token.

### Authentication

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | /api/v1/auth/register | Register a new user |
| POST | /api/v1/auth/login | Authenticate and issue session tokens |
| POST | /api/v1/auth/refresh | Rotate refresh token and issue access token |
| POST | /api/v1/auth/logout | Revoke refresh-token family and clear cookie |

### User and Settings

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/users/me | Read current profile |
| PATCH | /api/v1/users/me | Update allowed profile fields |
| PUT | /api/v1/users/me/password | Change password |

### Categories

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/categories | List current user's categories |
| POST | /api/v1/categories | Create a category |
| GET | /api/v1/categories/{id} | Read an owned category |
| PATCH | /api/v1/categories/{id} | Update an owned category |
| DELETE | /api/v1/categories/{id} | Deactivate an owned category |

### Transactions

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/transactions | Paginate/filter owned transactions |
| POST | /api/v1/transactions | Create an owned transaction |
| GET | /api/v1/transactions/{id} | Read an owned transaction |
| PATCH | /api/v1/transactions/{id} | Update an owned transaction |
| DELETE | /api/v1/transactions/{id} | Delete an owned transaction |

### Budgets

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/budgets | List owned budgets for a period |
| POST | /api/v1/budgets | Create an owned budget |
| GET | /api/v1/budgets/{id} | Read an owned budget |
| PATCH | /api/v1/budgets/{id} | Update an owned budget |
| DELETE | /api/v1/budgets/{id} | Delete an owned budget |

### Savings Goals

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/savings-goals | List owned goals |
| POST | /api/v1/savings-goals | Create an owned goal |
| GET | /api/v1/savings-goals/{id} | Read an owned goal |
| PATCH | /api/v1/savings-goals/{id} | Update an owned goal |
| DELETE | /api/v1/savings-goals/{id} | Delete an owned goal |
| PATCH | /api/v1/savings-goals/{id}/pause | Pause an owned goal |
| PATCH | /api/v1/savings-goals/{id}/resume | Resume an owned goal |
| PATCH | /api/v1/savings-goals/{id}/archive | Archive an owned goal |
| POST | /api/v1/savings-goals/{id}/contributions | Add a contribution |
| POST | /api/v1/savings-goals/{id}/withdrawals | Withdraw from a goal |
| GET | /api/v1/savings-goals/{id}/contributions | List contribution history |

### Recurring Transactions

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/recurring-transactions | List owned recurring definitions |
| POST | /api/v1/recurring-transactions | Create a recurring definition |
| PUT | /api/v1/recurring-transactions/{id} | Update an owned definition |
| PATCH | /api/v1/recurring-transactions/{id}/pause | Pause processing |
| PATCH | /api/v1/recurring-transactions/{id}/resume | Resume processing |
| POST | /api/v1/recurring-transactions/{id}/skip | Skip the next occurrence |
| GET | /api/v1/recurring-transactions/{id}/occurrences | List execution history |
| DELETE | /api/v1/recurring-transactions/{id} | Delete an owned definition |

### Advanced Analytics

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/analytics/financial-summary | Date-range financial totals and averages |
| GET | /api/v1/analytics/cash-flow | Daily, weekly, monthly, or yearly cash flow |
| GET | /api/v1/analytics/category-spending | Owned income or expense category totals |
| GET | /api/v1/analytics/period-comparison | Absolute and percentage period changes |
| GET | /api/v1/analytics/budget-performance | Read-only budget utilization |
| GET | /api/v1/analytics/savings-performance | Goal and contribution performance |

### Reports

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/reports/monthly | Monthly report preview |
| GET | /api/v1/reports/annual | Annual report preview |
| GET | /api/v1/reports/expenses | Expense report preview |
| GET | /api/v1/reports/income | Income report preview |
| GET | /api/v1/reports/budgets | Budget report preview |
| GET | /api/v1/reports/savings | Savings report preview |
| GET | /api/v1/reports/export | UTF-8 CSV export |

Phase 7 calculations use `BigDecimal` and Asia/Kolkata date boundaries. Savings rate is
`(income - expenses) / income * 100`; it is `0.00` when income is zero. Percentage
changes are omitted from a baseline of zero to avoid mathematically misleading values.
CSV exports use bounded transaction queries, escape commas/quotes/newlines, and include
only the authenticated user's records.

### Phase 6 Verification

- Flyway migrations V1–V7 are applied; V1–V6 are immutable and V7 protects recurring history.
- Hibernate `ddl-auto=validate` succeeds against the PostgreSQL 18 schema.
- Savings contributions use pessimistic locking and maintain a complete ADD/WITHDRAW ledger.
- Recurring occurrence processing uses the unique `(recurring_transaction_id, scheduled_date)` key.
- Scheduler processing uses Asia/Kolkata, bounded catch-up, end-date guards, and transaction-budget reuse.
- The frontend provides savings-goal and recurring-transaction pages at `/savings-goals` and `/recurring-transactions`.

### Analytics and Dashboard

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | /api/v1/dashboard | Read current-user dashboard summary |
| GET | /api/v1/analytics/monthly | Read monthly income and expense analysis |
| GET | /api/v1/analytics/yearly | Read yearly summary and trends |
| GET | /api/v1/analytics/categories | Read category spending analysis |

### Reports and Notifications

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | /api/v1/reports/csv | Generate a current-user CSV report |
| POST | /api/v1/reports/pdf | Generate a current-user PDF report |
| GET | /api/v1/notifications | List current-user notifications |
| PATCH | /api/v1/notifications/{id}/read | Mark an owned notification read |

## 10. Security Requirements

- Argon2id must be used for password hashing with work factors appropriate to the deployment.
- Access tokens must be short-lived and signed with RS256.
- Refresh tokens must be random, opaque, hashed at rest, rotated, and family-revocable.
- Refresh tokens and other session credentials must use secure HttpOnly cookies.
- Cookies must use Secure, HttpOnly, and SameSite attributes appropriate to deployment.
- CSRF protections must protect state-changing cookie-authenticated requests.
- CORS must allow only explicit, trusted frontend origins and required methods and headers.
- Spring Security must obtain identity from the authenticated principal.
- The application must reject or ignore frontend-supplied user IDs.
- Every repository query for financial data must contain ownership conditions.
- Database foreign keys and composite keys must prevent cross-user relationships.
- JPA entities must never be returned directly by controllers.
- Passwords, private keys, refresh-token values, and credentials must never be committed.
- API validation, authorization checks, and database constraints must provide defense in depth.
- Errors must not reveal account existence or internal system details.
- Security headers, HTTPS, and production cookie settings must be enforced.
- Actuator endpoints must exclude sensitive operational details from unauthenticated access.
- Logs must redact credentials, tokens, password fields, and personal financial payloads.

## 11. Testing Strategy

### Backend

- JUnit 5 and Mockito unit-test services, validation, and authorization decisions.
- Spring Boot Test integration-tests controllers and security configuration.
- Testcontainers starts real PostgreSQL 18 instances for Flyway and repository tests.
- Flyway migration tests verify schema constraints and upgrade behavior.
- Security tests verify authenticated and unauthenticated access, role checks, and ownership.
- Refresh-token tests cover rotation, expiry, replay, and family revocation.
- Transaction tests verify positive amounts, category ownership, and decimal totals.
- CSV/PDF tests verify content, format, and user isolation.

### Frontend

- Vitest and React Testing Library test components, hooks, forms, and TanStack Query flows.
- Zod and React Hook Form tests verify validation and submission behavior.
- Playwright tests verify registration, login, protected routes, and core financial flows.
- Browser tests cover logout, refresh behavior, and cross-user isolation from the UI.

### Quality Gates

- Unit and integration tests run on every pull request.
- Coverage is measured for authentication and financial business rules.
- No known critical security findings may be accepted.
- Builds and migrations must pass before merge.

### Phase 9 Docker and CI/CD

- The backend uses a Java 25 multi-stage Dockerfile and runs as a non-root user.
- The frontend uses Node for build and nginx-unprivileged for runtime.
- `infra/compose.full.yaml` provides PostgreSQL, backend, and frontend services with health checks.
- The existing PostgreSQL named volume is reused externally.
- Nginx proxies `/api` to the backend and provides React Router fallback.
- Containers use `no-new-privileges`, dropped capabilities, and read-only root filesystems.
- `.github/workflows/ci.yml` runs backend tests, frontend tests/build, Playwright, Docker builds,
  npm audit, secret-pattern checks, and critical Trivy image scans.

### Phase 9 Acceptance

- `http://localhost:18081` exposes the full-stack frontend and `/api` reverse proxy.
- PostgreSQL, backend, and frontend containers passed health checks.
- Synthetic registration, login, `/auth/me`, category lookup, expense creation, retrieval,
  logout, and refresh rejection passed through Nginx.
- The synthetic transaction remained queryable after backend, frontend, and PostgreSQL restart.
- Playwright 5-test container coverage passed on the localhost origin.
- GitHub Actions YAML is locally parsed and Compose-integrated; actual GitHub job execution
  requires a repository push.

### Phase 8 Verification

- PostgreSQL-backed Testcontainers coverage verifies V1–V7 migrations and concurrent savings
  contributions.
- The backend suite contains 31 unit/integration tests.
- Frontend Vitest and React Testing Library coverage includes authentication and service flows.
- Playwright Chromium coverage verifies login, registration validation, and protected-route behavior.
- CSV exports neutralize spreadsheet formula prefixes.
- Authentication POST endpoints use an instance-local 10-request-per-minute abuse limit.
- Security headers and no-store API caching are applied; detailed limitations are recorded in
  `docs/security-review.md`.
- Docker Compose smoke tests verify service startup.
- End-to-end tests cover a representative transaction and reporting workflow.

### Category and Transaction API

Authenticated category and transaction operations use the JWT subject as the owner ID.
The frontend never supplies or accepts a user ID for these resources.

- Categories support income and expense types, active status, color, icon, and
  case-insensitive uniqueness per owner and type.
- Referenced categories are not physically deleted; deactivation returns a conflict
  while the category remains referenced by transaction history.
- Transactions use `BigDecimal` and `NUMERIC(19,2)`, require positive amounts, and
  validate category ownership, active status, and category/type compatibility.
- Transaction list queries support stable pagination and allowlisted sorting fields.
  Cross-owner IDs return 404 rather than exposing resource existence.

### Budget and Alert Management

Overall budgets apply to all expense transactions in a month. Category budgets apply
only to expense transactions in the selected expense category. Utilization is
calculated by the backend using `BigDecimal` and positive `NUMERIC(19,2)` limits.

- Below 80% utilization: `ON_TRACK`
- 80% through below 100%: `WARNING`
- 100% or greater: `EXCEEDED`

The `budget_alerts` table persists one `WARNING_80` and one `EXCEEDED_100` alert
per monthly budget through unique `(budget_id, alert_type)` constraints. Transaction
changes re-evaluate affected periods without creating duplicate alerts.

## 12. Development Roadmap

1. **Foundation:** Create backend and frontend projects, shared configuration, Docker Compose, and CI.
2. **Database:** Add Flyway migrations for all tables, constraints, indexes, and composite foreign keys.
3. **Authentication:** Implement registration, Argon2id, RS256 access tokens, refresh rotation, logout, CSRF, and CORS.
4. **Users and Categories:** Add profile APIs and user-owned category management.
5. **Transactions:** Implement owned CRUD, validation, pagination, and category enforcement.
6. **Budgets:** Implement monthly budget definitions and utilization calculations.
7. **Savings:** Implement goal creation, contributions, progress, and completion.
8. **Dashboard:** Implement summary endpoints and frontend dashboard widgets.
9. **Analytics:** Implement monthly/yearly and category spending calculations.
10. **Reports:** Implement CSV and PDF report generation and downloads.
11. **Notifications:** Implement budget and goal notification events.
12. **Hardening:** Complete security review, accessibility checks, performance checks, and test coverage.
13. **Deployment Readiness:** Document configuration, run smoke tests, and prepare GitHub Actions automation.
