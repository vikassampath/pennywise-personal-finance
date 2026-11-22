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

## Test Coverage

- 31 backend tests passed in `mvnw.cmd clean verify`.
- 15 frontend Vitest/React Testing Library tests passed.
- 5 Chromium Playwright container acceptance tests passed.
- GitHub Actions is configured locally; its first GitHub-hosted execution is pending repository push.
- TypeScript application and node configuration checks passed.
- Production build passed.
- `npm audit --omit=dev` found zero production dependency vulnerabilities.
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
