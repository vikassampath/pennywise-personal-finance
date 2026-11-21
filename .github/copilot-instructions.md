# Copilot Instructions - Secure Personal Finance Platform

## Project Scope

Implement a secure modular-monolith personal finance platform with Java 25, Spring Boot 4.1.2, Spring Security, Spring Data JPA, PostgreSQL 18, React, and TypeScript.

Work only within the feature and module requested. Do not create unrelated files or modify existing behavior without evidence of a defect or requirement. Keep business rules, API contracts, migrations, tests, and documentation synchronized.

## Java and Spring Boot Conventions

- Use Java 25 language features only when the configured build and code style support them.
- Follow standard Java naming:
  - Packages and modules use lowercase kebab-case or package conventions already established.
  - Classes use PascalCase.
  - Methods, fields, and variables use camelCase.
  - Constants use UPPER_SNAKE_CASE.
- Use constructor injection; do not use field injection.
- Keep controllers thin:
  - Validate DTOs.
  - Obtain the authenticated principal.
  - Delegate to services.
  - Map responses to DTOs.
- Implement business rules in services, persistence in repositories, and HTTP concerns in controllers.
- Never return JPA entities from controllers or expose them in API response DTOs.
- Use records or dedicated request/response DTO classes.
- Use BigDecimal for all monetary calculations and NUMERIC(19,2) for database monetary columns.
- Never use floating-point types for money or currency calculations.
- Use Jakarta Bean Validation on request DTO fields and domain invariants.
- Use centralized exception handling and stable, non-sensitive error DTOs.
- Use package boundaries to preserve the modular-monolith structure.
- Prefer immutable DTOs and explicit result types where practical.
- Keep transactions at service boundaries and use the smallest practical transaction scope.
- Configure Hibernate timezone and locale explicitly when dates or reporting periods depend on them.
- Do not use Hibernate ddl-auto=update or create.
- Keep Flyway as the only database schema source of truth.
- Use Spring Boot Actuator only with production-safe endpoint exposure.
- Add no secrets or private keys to source control or configuration defaults.

## React and TypeScript Conventions

- Use strict TypeScript and explicit public component and hook types.
- Prefer named exports for shared modules; keep local components local until reuse requires extraction.
- Use function components and hooks.
- Use React Router for routing and route guards.
- Use TanStack Query for server state and caching.
- Use Axios for HTTP calls through a shared configured client.
- Use React Hook Form with Zod resolvers for forms.
- Use Tailwind CSS 4 and shadcn/ui patterns consistently.
- Use Lucide React icons and Recharts for approved charting.
- Keep components focused on presentation and interaction; place API calls in typed services or hooks.
- Define API DTO types independently from UI form types and map where needed.
- Never include userId in form payloads for user-owned financial data.
- Do not store access or refresh tokens in localStorage or sessionStorage.
- Store only short-lived access-token state in memory and rely on secure HttpOnly refresh cookies.
- Provide loading, empty, permission, and error states for server-backed views.
- Format INR amounts and Asia/Kolkata dates in a shared utility.
- Use accessible labels, keyboard support, semantic HTML, and visible focus states.
- Keep module folders feature-oriented and avoid cross-feature deep imports.

## Architecture and Folder Organization

### Backend Module Layout

Each backend module should follow this conceptual structure:

```text
backend/
  src/main/java/com/example/finance/<module>/
    api/                 # controllers and request/response DTOs
    application/         # services and use cases
    domain/              # entities and domain logic
    infrastructure/      # repositories and integrations
    config/              # module-local configuration
```

Allowed flow:

```text
Controller -> Service -> Repository -> Database
```

Use DTOs at API boundaries and ownership-aware services. Do not add direct controller-to-repository calls or expose JPA entities. Shared behavior belongs in common only if it is genuinely cross-module.

Backend modules:

- auth
- user
- category
- transaction
- budget
- savings
- analytics
- report
- notification
- common

### Frontend Module Layout

```text
frontend/src/
  modules/<feature>/
    components/
    hooks/
    pages/
    services/
    types/
    schemas/
  components/            # shared app components
  lib/                   # Axios, formatters, date/currency helpers
  routes/
```

Frontend modules:

- authentication
- dashboard
- transactions
- categories
- budgets
- savings
- analytics
- reports
- settings

## Database and Flyway Rules

- PostgreSQL 18 is the target database.
- Every schema change is introduced through a versioned Flyway migration.
- Never edit an applied migration. Add a new migration for corrections.
- Use Flyway migration names in chronological form, for example V1__create_app_users.sql.
- Use UUID primary keys.
- Use NUMERIC(19,2) for money.
- Store timestamps with timezone where appropriate.
- Include created_at and updated_at columns on mutable domain tables.
- Add foreign keys, appropriate indexes, unique constraints, and check constraints.
- Enforce user ownership through:
  - user_id in every user-owned table,
  - ownership predicates in repository and service queries,
  - composite foreign keys for category relationships,
  - application authorization checks.
- Use composite foreign keys where both category_id and user_id must identify the same owner.
- Prevent null or cross-owner category references.
- Add indexes for common ownership and date filters, for example user_id plus transaction_date.
- Avoid destructive migrations in a feature unless explicitly required and approved.
- Document migration rationale in the migration or adjacent implementation notes where needed.
- Never use raw SQL that can bypass ownership rules in financial read/write paths.
- Map JPA entity names and column names to the migration schema explicitly.
- Use entity auditing only if it is consistent with migration columns and timezone conventions.

## Authentication and Authorization

- Implement custom registration and login.
- Hash passwords with Argon2id.
- Never log or return password values or password hashes.
- Sign access JWTs with RS256.
- Issue short-lived access tokens and random opaque refresh tokens.
- Store only refresh-token hashes in PostgreSQL.
- Rotate refresh tokens after successful use.
- Detect reuse of revoked refresh tokens and revoke the token family.
- Store refresh tokens in secure HttpOnly cookies.
- Apply Secure, HttpOnly, and deployment-appropriate SameSite cookie attributes.
- Implement CSRF protection for cookie-authenticated state changes.
- Restrict CORS to explicit trusted origins.
- Obtain user identity from Spring Security's authenticated principal.
- Never trust frontend-provided userId values.
- Apply ownership checks in controllers, services, repositories, and database constraints.
- Return 401 for unauthenticated requests and 403 for authenticated but unauthorized requests.
- Use generic authentication errors to reduce account enumeration.
- Keep private keys, credentials, and JWT key material outside source control.
- Revoke refresh-token families on logout and reuse detection.
- Keep access tokens short-lived and avoid storing unnecessary personal data in claims.

## API Conventions

- Base REST endpoints under /api/v1.
- Use resource-oriented plural paths.
- Use JSON for API DTO requests and responses unless serving a report file.
- Use POST for creation, PATCH for partial update, PUT only for full replacement, and DELETE for removal.
- Use server-generated UUID identifiers.
- Validate all request fields and reject unknown or dangerous input through API defaults.
- Use standard HTTP status codes:
  - 200 for successful read/update,
  - 201 for creation,
  - 204 for successful deletion when no body is required,
  - 400 for invalid input,
  - 401 for missing or invalid authentication,
  - 403 for forbidden access,
  - 404 for resources that do not exist or should remain undiscoverable,
  - 409 for conflicts,
  - 422 for domain validation when appropriate.
- Return consistent error bodies with code, message, and optional field details.
- Do not expose stack traces, SQL, database names, account existence, or internal IDs beyond the resource contract.
- Paginate list endpoints and include stable page metadata.
- Support date range parameters for transaction and analytics queries.
- Filter all list endpoints by the authenticated user.
- Return DTOs, never JPA entities.
- Use INR and Asia/Kolkata defaults in backend contracts and frontend formatters.

## Testing Requirements

- Write JUnit 5 tests for services and domain rules.
- Use Mockito to isolate unit dependencies.
- Use Spring Boot Test for application-context, MVC, security, and integration behavior.
- Use Testcontainers for PostgreSQL-backed repository and migration tests.
- Test:
  - authenticated and unauthenticated paths,
  - cross-user access attempts,
  - refresh-token rotation and reuse,
  - password hashing and login,
  - category ownership,
  - transaction validation and totals,
  - budget uniqueness and limits,
  - savings progress and constraints,
  - report content and isolation,
  - Flyway migrations and constraints.
- Use Vitest and React Testing Library for components and hooks.
- Use Playwright for protected-route and end-to-end flows.
- Test loading, error, empty, success, and permission states.
- Keep tests deterministic and independent of wall-clock time by controlling dates and clocks.
- Do not weaken assertions or suppress failing tests to make a build pass.
- Run the smallest relevant test target first, then the broader suite when the change affects shared behavior.

## Git Conventions

- Initialize Git only when explicitly requested or by project setup instructions.
- Never commit credentials, private keys, token values, local environment files, or generated secrets.
- Use small, focused commits.
- Use imperative commit subjects, for example:
  - Add transaction ownership enforcement
  - Implement refresh-token rotation
  - Create monthly budget migration
- Separate schema, backend, frontend, and documentation changes when practical.
- Include migration files and matching entity/repository changes in the same commit.
- Do not rewrite shared history or amend commits unless explicitly requested.
- Ensure tests and builds pass before a commit or pull request.
- Never include generated build output or dependency directories.

## Documentation Standards

- Keep docs/project-specification.md aligned with implemented architecture and requirements.
- Document public API behavior, authentication, configuration, and operational constraints.
- Keep examples accurate and avoid secrets or environment-specific values.
- Record domain decisions and migration intent concisely.
- Update documentation in the same change as directly affected behavior.
- Use Mermaid for architecture or entity-relationship diagrams where useful.
- Prefer lists and tables for requirements and endpoint contracts.
- Do not document planned implementation as if it already exists.
- Do not create unnecessary documentation or planning files.

## Feature-by-Feature Implementation Rules

### Authentication

- Implement registration and login with Argon2id.
- Implement RS256 access tokens and opaque refresh-token rotation.
- Implement reuse detection and family revocation.
- Configure secure cookies, CSRF, CORS, and generic authentication failures.
- Add backend security tests before considering the feature complete.

### User

- Expose only the authenticated profile through /users/me.
- Never accept a userId to change or read another account.
- Protect password changes with the current credential and enforce password policy.

### Categories

- Scope categories to the authenticated user.
- Enforce unique names per user and category type.
- Use composite ownership for category references.
- Prefer deactivation over deletion when historical transactions exist.

### Transactions

- Scope every query and mutation to the authenticated principal.
- Require a positive BigDecimal amount and NUMERIC(19,2) persistence.
- Validate category existence, type, and ownership in the same request.
- Use a database transaction for write operations.
- Support pagination and date/type/category filters.

### Budgets

- Scope budgets to the authenticated user.
- Prevent duplicate monthly or category budget combinations.
- Validate month, currency, and positive limits.
- Calculate utilization with BigDecimal and Asia/Kolkata reporting dates.
- Mark near-limit and overspent states without mutating transaction data.

### Savings

- Scope goals to the authenticated user.
- Validate target and current amounts with database constraints.
- Use BigDecimal for progress calculations.
- Avoid direct manual updates that could create inconsistent contribution history unless a contribution model is explicitly added.

### Dashboard

- Scope all totals to the authenticated user.
- Use the Asia/Kolkata time zone for period boundaries.
- Do not expose raw SQL or internal finance calculations.
- Use DTO summaries suitable for direct frontend rendering.

### Analytics

- Return read-only calculated summaries.
- Aggregate in a timezone-aware and pagination-safe manner.
- Use BigDecimal at API and service boundaries.
- Avoid loading full transaction collections solely to calculate totals.

### Reports

- Generate CSV and PDF reports only for the authenticated user's data.
- Validate the report period and include currency/timezone metadata.
- Stream large report output when practical.
- Test that no cross-user data can enter exports.
- Use safe filenames and no sensitive values in logs.

### Notifications

- Keep notifications user-owned and queryable only by their owner.
- Mark notifications read only after ownership validation.
- Use asynchronous delivery only where it cannot compromise database consistency.
- Keep notification failures isolated from core financial writes.
