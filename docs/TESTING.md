# StudyMark — Testing & Quality Strategy

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Testing strategy

| Test level | Tools | Coverage |
|---|---|---|
| Unit | JUnit, Mockito | Policies, validation, quotas, storage orchestration, version handling |
| Web/security | MockMvc | DTO validation, session/CSRF, RBAC, ownership and error responses |
| Persistence | Testcontainers PostgreSQL | Flyway, constraints, JSONB, indexes, locking, cleanup jobs |
| Storage contract | Temporary local storage + isolated R2 test bucket | Upload, range/read, signed URLs, expiry, deletion and failure cleanup |
| Frontend | Existing frontend test runner + browser E2E (proposed Playwright) | Reader geometry, saved/error feedback, two-user privacy |
| Performance | Representative PDF fixtures and load tests | JVM memory, upload concurrency, database pool, range requests and cold starts |

Release-blocking scenarios:

1. Two accounts can read the same published PDF; A's annotations are never visible to B or an admin.
2. B cannot discover, open, update or delete A's personal PDF, annotations or progress even with guessed UUIDs.
3. Text and region highlights persist after reload, zoom, resize, page rotation and another session; multiline selection stays aligned.
4. Invalid, encrypted, oversized, corrupt or over-page-limit PDFs are rejected safely; no orphan uploads or leaked temporary files.
5. Admin publication works and ordinary users receive denial; unpublish stops new access while old signed URLs expire within policy.
6. Stale annotation updates return 409 and preserve user input; server errors never produce false saved feedback.
7. Storage/DB failures during upload and delete result in retries/reconciliation; simultaneous uploads respect quota.
8. CSRF, CORS, session fixation/logout, credentialed browser requests and unauthorized file reads behave as designed.
9. A clean database migrates successfully; a restored backup supports real document access and annotations.
10. End-to-end staging/demo smoke tests run over HTTPS with the production-style storage path.

Use synthetic/non-sensitive PDF fixtures and test accounts, not real private user documents.

## Test execution plan

Once the Maven Wrapper and test dependencies are available, run `./mvnw clean verify` (Windows: `.\mvnw.cmd clean verify`). Integration tests need a running Docker engine and disposable PostgreSQL. Never target a production database or production bucket. Separate R2 integration checks from default local tests and supply only restricted test credentials.

| Gate | Required evidence |
|---|---|
| Pull request | Build, unit and integration reports; ownership and error regressions |
| Release candidate | Security checks, full browser journeys, memory and quota tests |
| Deployment | HTTPS smoke checks, migrations, restore exercise and rollback verification |

Record result, environment, date, commit SHA and unresolved defects. All tests are planned until executed. See [Requirements](REQUIREMENTS.md) and [Development plan](DEVELOPMENT_PLAN.md).
