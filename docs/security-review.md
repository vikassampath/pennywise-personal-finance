# PennyWise Security Review

## Verified Controls

- Passwords are hashed with Spring Security Argon2id; raw passwords are not persisted.
- Access JWTs use RS256 with issuer and audience configuration.
- Refresh tokens are random opaque values; only SHA-256 hashes are persisted.
- Refresh-token rotation and family reuse revocation are implemented.
- Logout and logout-all revoke the appropriate refresh token family or all user families.
- Access tokens remain in memory and refresh tokens remain in HttpOnly cookies.
- State-changing cookie authentication uses CSRF protection.
- CORS is restricted to the configured frontend origin.
- API ownership queries obtain the user UUID from the authenticated JWT subject.
- CSV exports escape commas, quotes, and embedded newlines.
- CSV exports prefix formula-risk values beginning with `=`, `+`, `@`, tab, carriage return, or newline with a single quote.
- API responses include `no-store`, `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, and `Permissions-Policy`.
- Authentication endpoints have an instance-local fixed-window limit of 10 POST requests per minute per IP and URI.
- A PostgreSQL Testcontainers test verifies concurrent savings contributions use separate database contexts and preserve the final balance.
- Public `/error` handling is permit-listed so malformed or rejected public requests receive
  stable API error responses rather than forwarding to a protected authorization route.
- Axios is upgraded from 1.21.1 to 1.23.0, addressing CVE-2026-144616 (GHSA-26pv-57r2-4g6r).
  The post-upgrade advisory scan found no known Axios CVEs.
- Spring Boot is upgraded to 4.1.3 and its managed Tomcat core to 11.0.29 for
  CVE-2026-59414 and CVE-2026-118028. A targeted post-upgrade advisory scan found no known
  CVEs in these two artifacts; the GitHub Actions Trivy rescan is pending.

## Test Coverage

- Historical Phase 9 verification recorded 31 backend tests passing.
- Current local Java 25 `mvnw.cmd clean verify` discovered 31 tests: 29 passed, 1 errored, and 1 skipped. `FinanceApiApplicationTests.contextLoads` could not connect to PostgreSQL at `localhost:5432`; the Testcontainers concurrency test was skipped because Docker was unavailable.
- GitHub Actions run #5 backend verification passed with its PostgreSQL service. In run #6, 30 of 31 tests passed; the concurrent savings integration test returned 7 successful operations because its withdrawal could race ahead of the additions from an initial balance of zero. The working tree seeds the goal through the service before concurrent operations, preserving all eight success assertions; local test compilation passes, but the full rerun is pending.
- The current Spring Boot 4.1.3 / Tomcat 11.0.29 `mvnw.cmd -DskipTests package` build passed locally.
- `npm ci` succeeded; all 15 frontend Vitest/React Testing Library tests passed.
- TypeScript application/node checks and frontend production build passed; the Vite home route returned HTTP 200.
- `npm audit --omit=dev` found zero production dependency vulnerabilities after upgrading Axios to 1.23.0.
- Local and production Compose validation passed. GitHub Actions run #5 built both Docker images and validated Compose; its Trivy backend scan found CVE-2026-118028 in Tomcat 11.0.27 and CVE-2026-59414 in Spring Boot Security 4.1.2. The versions are patched and passed a targeted advisory rescan. Run #6 rebuilt both images, validated Compose, and passed Trivy critical-severity scans for both images.
- GitHub Actions run #5 on commit `2c7de11` passed backend verification, frontend checks, production npm audit, image builds, and Compose validation. Playwright failed before browser tests because the backend container was unhealthy; the workflow-created test private key was owner-only while the backend runs as non-root.
- Run #4 on commit `2883222` also failed because Linux could not execute `backend/mvnw` (mode 100644); run #5 confirmed the wrapper mode fix. The Axios fix is in `2c7de11`; wrapper fix is in `8b31452`. Run #6 passed frontend, security, Docker builds/scans, Compose, and all 5 Playwright container journeys; backend failed one concurrency test because its withdrawal could race against an empty starting balance. The test fixture fix is prepared for run #7.
- Maven dependency tree inventory was generated locally.
- A Maven dependency-check plugin is not configured; no claim of CVE-free dependencies is made.

## CSV Limitations

Transaction CSV exports are bounded to 200 rows. This prevents unlimited memory usage but is
not a complete paginated export. Large-report pagination or streaming is recommended before
production use.

## Rate-Limit Limitation

The authentication limiter is in-memory and instance-local. It protects a single application
instance but is not suitable for horizontally scaled deployments. Use a shared Redis or
database-backed limiter for multi-instance production deployment.

## Remaining Recommendations

- Complete deployment only after a provider is selected and secure PostgreSQL persistence, RSA key management, managed production secrets, and HTTPS are configured and verified.
- The local Docker daemon was unavailable during this review; local container builds, health checks, and Playwright container tests remain unverified.
- Verify the deterministic concurrent-savings test on the next GitHub Actions run.
- Add request authentication for the complete Playwright two-user ownership suite.
- Add Testcontainers integration workflows for every complete API workflow.
- Add HSTS enforcement at the HTTPS reverse-proxy or web-server layer.
- Add distributed rate limiting and configurable alert thresholds.
- Run OWASP dependency and container scanning in CI.
- Add CSP and trusted CDN-specific security policy configuration before production deployment.
- Add a non-root PostgreSQL runtime policy in a production-specific Compose override if supported
  by the deployment platform.
- Replace the instance-local rate limiter and add distributed abuse controls before horizontal scaling.

This review confirms implemented controls and tests; it does not guarantee that the application
is free of vulnerabilities.
