# StudyMark — Deployment & DevOps

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Environments and configuration

| Environment | Runtime | Database | PDF storage | Intended purpose |
|---|---|---|---|---|
| `dev` | Eclipse or Maven Wrapper, Java 21 | Local PostgreSQL via Compose | Local private filesystem | Development |
| `test` | Maven + Testcontainers | Disposable PostgreSQL | Temporary isolated storage | Automated verification |
| `prod` | Versioned Java 21 Docker image | Neon (proposed) | Private R2 Standard | Live application |
| Staging (later) | Separate deployment | Separate database | Separate R2 bucket | Pre-release tests |

Example environment variables (map to application properties; no actual credentials):

```dotenv
SPRING_PROFILES_ACTIVE=dev
SERVER_PORT=8080
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/studymark
SPRING_DATASOURCE_USERNAME=studymark
SPRING_DATASOURCE_PASSWORD=
STUDYMARK_ALLOWED_ORIGINS=http://localhost:5173
STUDYMARK_STORAGE_ROOT=./local-storage
STUDYMARK_MAX_PDF_BYTES=25000000
STUDYMARK_MAX_PDF_PAGES=1000
STUDYMARK_USER_QUOTA_BYTES=100000000
R2_ACCOUNT_ID=
R2_BUCKET=
R2_ACCESS_KEY_ID=
R2_SECRET_ACCESS_KEY=
```

In production use Neon-provided JDBC connection details with verified TLS, correctly sized HikariCP limits and separate migration credentials if required. R2's S3 endpoint uses the account ID and SDK region `auto`; configure signing/path style according to current SDK compatibility. Store secrets in local environment or hosting secret configuration, never commit `.env` or use secrets in Docker build layers. Spring Boot does not automatically import arbitrary `.env` files; supply variables through Compose, Eclipse run configuration or shell/host settings.

Recommended developer checks on Windows:

```powershell
java -version
.\mvnw.cmd -v
docker compose up -d postgres
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

The system default Java is currently 17; configure the terminal or Maven toolchains to use JDK 21 before these commands. Eclipse project JDK is already verified as 21. Run configuration and Maven compiler target must also be 21. The Compose service name `postgres` is a proposed implementation detail.

## DevOps, hosting and domain architecture

| Service | Proposed provider | MVP approach |
|---|---|---|
| Frontend | Vercel | Existing React/Vite deployment; retain for eligible personal/noncommercial usage |
| Backend | Render | Single Docker web service; free demo tier initially if memory allows |
| PostgreSQL | Neon | Managed database, colocate near backend where possible |
| PDF object storage | Cloudflare R2 | Standard private bucket; accepted preference |
| DNS | Cloudflare DNS | Manage `stdev.online` records if DNS is delegated there |
| TLS | Hosting-managed certificates | Enforce HTTPS |
| Registry | GitHub Container Registry (GHCR) | Versioned immutable build artifacts |
| CI/CD | GitHub Actions | Automated build, tests, scan, deploy |
| Monitoring | UptimeRobot or equivalent | External availability monitoring |

### Domain conventions

| Hostname | Purpose | Phase |
|---|---|---|
| `stdev.online` | Existing root/developer domain; preserve current services | Existing |
| `studymark.stdev.online` | Frontend | MVP |
| `api-studymark.stdev.online` | REST API | MVP |
| `staging-studymark.stdev.online` | Separate staging frontend | Later |
| `api-staging-studymark.stdev.online` | Separate staging API | Later |
| `status.stdev.online` | Optional status page | Later |

DNS record plan: create `CNAME studymark → <frontend-host-target>` and `CNAME api-studymark → <backend-host-target>` using actual provider-supplied values after deployment. Verify domain ownership, certificate provisioning and DNS resolution. Keep records DNS-only initially if required by hosting validation, then evaluate proxy support. Preserve existing records including email/MX if migrating DNS. Do not expose a public R2 subdomain; use the private S3 endpoint and temporary URLs.

### Docker requirements

Multi-stage build on Java 21 with Maven Wrapper; final image uses a patched Java 21 runtime, non-root user, minimal dependencies, and no build-time secrets. Bind to the host-provided port. Use bounded JVM heap, multipart limits, temporary-file cleanup, graceful shutdown and container-aware memory settings. Use Docker Compose for local PostgreSQL with a named volume; production containers must be disposable and store no durable user PDFs locally.

## CI/CD and release management

```mermaid
flowchart LR
    A[Pull request] --> B[Compile + unit tests]
    B --> C[Integration + security tests]
    C --> D[Merge to protected main]
    D --> E[Build Docker image]
    E --> F[Scan image]
    F --> G[Push SHA-tagged image to GHCR]
    G --> H[Deploy approved artifact]
    H --> I[Health + smoke tests]
    I --> J[Release verified]
```

- PR checks: Java 21 setup, Maven dependency cache, `./mvnw -B clean verify`, Testcontainers with a supported Docker runner; test reports retained. Add frontend CI for build/lint/tests in its own repo.
- Main branch: require passing checks; build once and tag by commit SHA, scan with Trivy and publish the immutable artifact. Apply a documented severity/exception policy; do not ignore critical vulnerabilities silently.
- Deployment: use a Render-supported mechanism that deploys the tested image/digest; disable competing auto-deploy mechanisms if necessary. If the chosen free plan cannot pull the desired registry image, use the platform's verified Docker build workflow until upgrading; avoid claiming exact artifact promotion until tested.
- Post-deploy: verify readiness/health, migrations, login, protected endpoint, representative PDF and annotation save on isolated test data. Keep production smoke credentials protected.
- Rollback: redeploy prior healthy image digest; use backward-compatible expand/contract schema migrations because rolling back code does not undo database changes. Test recovery before destructive migrations.
- Use restricted GitHub token permissions, protected deployment secrets, pinned trusted actions and no production secrets in untrusted PR workflows.

## Infrastructure cost and capacity

Cloudflare R2 was selected for its S3-compatible interface and previously discussed Standard free allowance: 10 GB-month storage, 1 million Class A operations and 10 million Class B operations per month, with no R2 internet egress charge. Uploads/listing are primarily Class A; downloads/range reads are Class B. Annotation edits hit PostgreSQL, not R2. One reader open may generate many range requests.

Illustrative storage-only estimates at 10 PDFs per user and 5 MB average (decimal units, constant monthly storage, previously discussed $0.015/GB-month beyond free allowance):

| Users | Storage | Estimated monthly R2 storage charge |
|---:|---:|---:|
| 100 | 5 GB | $0.00 |
| 200 | 10 GB | $0.00 |
| 1,000 | 50 GB | $0.60 |
| 5,000 | 250 GB | $3.60 |
| 10,000 | 500 GB | $7.35 |

These are planning examples, not live quotes. Operation charges, backups, taxes and other hosting costs are excluded. Provider terms can change; verify official pricing at deployment. Free allowances are account-level, not per user, and are not hard spending caps. Quotas, global storage limits, rate limits, usage alerts and billing reviews are mandatory before open registration.

| Infrastructure | Demo planning assumption | Public product consideration |
|---|---|---|
| Render | Free if resource limits permit; cold starts and constrained RAM | Upgrade to always-on instance sized by JVM/PDF load tests |
| Neon | Free eligible tier | Monitor compute, storage, connections and restore retention |
| Vercel | Hobby for eligible personal/noncommercial use | Change plan/provider before commercial use |
| Cloudflare R2 | Free within allowances | Pay for excess storage/requests; verify billing setup |
| GitHub Actions/GHCR | Free within applicable quotas | Review private repo minutes/storage/transfer policies |
| Domain/DNS/TLS | Existing domain; eligible managed DNS/TLS | Budget renewal and optional paid features |

A demo can potentially operate at $0 incremental monthly cost, but production should not depend on a guarantee of free infrastructure. Confirm all plan terms and actual hosting fit before launch.

## Deployment sequence (checklist)

- [ ] Validate local JDK 21 Maven build, container memory and representative PDF fixtures.
- [ ] Provision isolated test and production PostgreSQL/R2 resources; configure TLS and scoped credentials.
- [ ] Build the backend Docker image and configure host port, profiles and secrets.
- [ ] Deploy via the verified provider-supported workflow; confirm migrations and health.
- [ ] Connect frontend to the API and configure exact CORS origins and R2 range access.
- [ ] Add provider-supplied DNS records, confirm HTTPS, and run login/upload/annotation/delete smoke tests.
- [ ] Confirm plan eligibility, billing alerts, quotas, backup/restore and rollback.

## Official implementation references

- [Docker](https://docs.docker.com/) · [GitHub Actions](https://docs.github.com/en/actions)
- [Render pricing](https://render.com/pricing) · [Neon pricing](https://neon.com/pricing) · [Vercel plans](https://vercel.com/pricing)
- [R2 pricing](https://developers.cloudflare.com/r2/pricing/) · [R2 S3 API](https://developers.cloudflare.com/r2/api/s3/)

Pricing is carried forward from the master plan; it has not been freshly audited for this documentation split. No DNS records or cloud resources were created. See [Runbook](RUNBOOK.md).
