# StudyMark — Development Plan & Release Gates

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Implementation roadmap

Work in vertical slices and merge only tested increments. No fixed completion dates are imposed in this revision; backend implementation and integration are the active priorities. Scope changes require updating the acceptance criteria and decision log.

| Phase | Deliverables | Exit gate |
|---|---|---|
| 0 — Contract & baseline | Inspect actual frontend mock/API contracts (and any frontend `API.md`), `pom.xml`, Java version and reader geometry; inventory mocked APIs and current behavior | Contract reconciled; Java 21 Maven build works; annotation geometry verified |
| 1 — Backend foundation | Package-by-feature, PostgreSQL Compose, Flyway, error model, profiles, DTO validation | Clean migration and tests pass |
| 2 — Identity & permissions | User persistence, session login/logout, CSRF, CORS, admin provisioning, ownership policies | Authentication and cross-user denial tests pass |
| 3 — Personal document vertical slice | Local storage adapter, upload validation, metadata/list/read/delete, cleanup | Authorized PDF opens in frontend; invalid files and failure paths tested |
| 4 — Annotations | Text/region/page annotation CRUD, stable anchors, optimistic locking, reader integration | Multiline/region annotations survive reload and device/zoom changes |
| 5 — Shared library | Admin draft, publish/unpublish/archive; user library and isolation | Two-user/admin E2E tests pass |
| 6 — P1 study state | Progress, bookmarks, metadata filters and My Highlights as scope permits | All included feature tests pass; no P0 regressions |
| 7 — R2 integration | Private bucket, SDK adapter, presigned URLs, CORS, quotas, retries | Production-style file access and lifecycle tested |
| 8 — DevOps & hardening | Dockerfile, CI/CD, security scan, metrics, backup/restore, failure and load tests | Repeatable build and verified deployment artifact |
| 9 — Deploy & validate | Hosting, DNS, HTTPS, migrations, smoke tests, privacy and operator runbook | Release checklist signed off; invite limited pilot users |

**Next actionable task:** review the draft [API contract](API.md), actual frontend calls and `pom.xml`, confirm the existing mocked requests/response types, then establish local PostgreSQL and the first Flyway migration. Do not redesign the already-built frontend or implement R2 before validating the core document flow.

## MVP release checklist

- [ ] P0 requirements FR-01–FR-13 implemented and accepted.
- [ ] Existing frontend contract reconciled with OpenAPI and actual API responses.
- [ ] Java 21 Maven build and automated tests pass in CI.
- [ ] Private uploads and annotations isolated from all other users, including administrators.
- [ ] Upload size/page limits, quota, rate limits and parsing bounds enforced.
- [ ] Text/region annotation anchors stable across resize, zoom and reload.
- [ ] Signed URLs expire, bucket is private, and CORS/CSRF/session behavior is tested.
- [ ] Unpublication, deletion, upload failures and cleanup retries verified.
- [ ] No credentials committed; dependency/container security issues reviewed.
- [ ] Database migrations and backup/object restore tested.
- [ ] HTTPS frontend and API subdomains resolve and are verified.
- [ ] Monitoring, cost alerts, operator runbook and rollback procedure work.
- [ ] Privacy policy, content rights, account recovery/deletion and abuse handling reviewed before unrestricted public sign-ups.
- [ ] README, API contract, architecture decisions and known limitations documented.

## Risks, decisions and open questions

| Decision / risk | State | Resolution or next step |
|---|---|---|
| Java 21 + Spring Boot modular monolith | Baseline | Keep current backend; verify dependencies against actual POM. |
| PostgreSQL metadata + separate PDF storage | Baseline | No PDF BLOBs; use Flyway and protected storage. |
| Cloudflare R2 Standard | Accepted | Integrate behind storage interface after local vertical slice. |
| Session-based auth with JDBC | Proposed implementation | Reconcile login/CSRF/current-user flows with frontend contract. |
| Render, Neon, GHCR, Cloudflare DNS, monitoring | Proposed | Verify plan eligibility, region, runtime memory and deployment integration. |
| Subdomain names | Proposed | Confirm existing DNS records and provider targets before changes. |
| 25 MB, 1,000 pages | Working baseline | Latest discussion supersedes older 200-page limit; benchmark actual resource usage. |
| 100 MB quota, five-minute URL TTL | Proposed | Validate cost, usability and revocation requirements; tune before launch. |
| Frontend contract and actual `pom.xml` | Not available in reviewed material | Inspect actual repository files before implementation; endpoint extensions in this plan are proposals. |
| R2/DB consistency | Known technical risk | Durable cleanup/reconciliation, idempotent deletion and failure tests. |
| Annotation drift | Known technical risk | Verified coordinate adapter and regression fixtures. |
| Free-tier limits and plan restrictions | Known operational risk | Re-check current provider terms, load test and monitor usage. |
| Privacy, malware and copyright | Public-launch risk | Define policies, enforce access, restrict upload abuse and plan moderation/takedown. |
| Offline editing / OCR / AI | Deferred | Keep out of P0; evaluate only after core product is stable. |

Changes relative to the October 25 v1.0 specification: the frontend has progressed to a reported public/mock-API deployment; backend implementation has started; Java 21 runtime is verified; region annotations are explicitly included; the working page limit is raised from 200 to 1,000; R2 is selected instead of unspecified future object storage; the DevOps, DNS, CI/CD, security and cost plan is expanded. Older timeboxed deadlines are superseded by milestone gates, not by a new promised delivery date.

## Progress tracking

Mark a phase complete only when its exit gate has evidence (PR, test report or verified demo). Current confirmed milestone: Java 21 runtime in Eclipse. No remaining implementation or infrastructure milestone is marked complete. Keep DSA and interview preparation protected; avoid parallel technology expansion.

Use [TESTING.md](TESTING.md) for acceptance evidence and [DEPLOYMENT.md](DEPLOYMENT.md) for cloud rollout.
