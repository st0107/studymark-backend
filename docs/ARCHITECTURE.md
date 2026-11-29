# StudyMark — System Architecture

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Technology stack

| Layer | Technology | Role |
|---|---|---|
| Frontend | React, TypeScript, Vite, PDF.js | Reader, libraries, annotations and admin UI |
| Language/runtime | Java 21 LTS | Backend and build runtime |
| Application | Spring Boot, Spring MVC | Modular monolith and REST |
| Security | Spring Security, Spring Session JDBC, BCrypt | Authentication, session persistence, RBAC and ownership |
| Persistence | PostgreSQL, Spring Data JPA, Hibernate, HikariCP | Relational data and connection pooling |
| Schema | Flyway | Versioned migrations |
| Validation | Jakarta Bean Validation | DTO input validation |
| PDF processing | Apache PDFBox | Parse/validate PDFs and determine page count |
| PDF storage | Local filesystem (dev), Cloudflare R2 Standard (prod) | Private immutable PDF objects |
| Storage client | AWS SDK for Java 2.x | R2 S3-compatible client and presigner |
| Build | Maven + Maven Wrapper | Reproducible builds |
| API docs | Springdoc OpenAPI / Swagger UI | API contracts and interactive local testing |
| Tests | JUnit, Mockito, MockMvc, Testcontainers | Unit, HTTP/security and real PostgreSQL integration |
| API client | Postman | Manual development verification |
| Logging/metrics | SLF4J, Logback, Spring Boot Actuator, Micrometer | Health and operational insight |
| Version control | Git, GitHub | Source control |
| DevOps | Docker, Docker Compose, GitHub Actions, GHCR | Packaging, local services, CI/CD, versioned images |
| Cloud (proposed) | Render, Neon, Vercel, Cloudflare DNS | Backend, database, frontend, DNS |
| Security checks (proposed) | Dependabot, Trivy | Dependency/image vulnerability scanning |
| Monitoring (proposed) | UptimeRobot or equivalent | External uptime checks |

Pin verified compatible dependency versions in `pom.xml` and use the Spring Boot dependency management BOM. The installed Spring Boot version has not been inspected; verify Springdoc, Flyway/PostgreSQL module, PDFBox and SDK compatibility before adding dependencies. Do not introduce microservices, Kafka, Kubernetes, Redis, Elasticsearch or GenAI infrastructure in P0.

## System architecture

```mermaid
flowchart TD
    U[Desktop / Smartphone / E Ink browser]
    U --> F[React + TypeScript + PDF.js]
    F -->|HTTPS REST + session cookie| B[Spring Boot modular monolith]
    B -->|JDBC TLS| D[(PostgreSQL)]
    B -->|Validate / upload / delete| R[(Private Cloudflare R2)]
    B -->|Authorize and issue temporary URL| F
    F -->|Signed HTTPS GET / Range| R
    G[GitHub Actions] -->|Test / build / publish| C[GHCR]
    C -->|Deploy pinned image| B
    M[Uptime monitoring] -->|Health checks| B
```

The diagram represents the proposed production architecture. Cloudflare DNS resolves the application domains; it is not automatically a reverse proxy for every request. Local development replaces R2 with private filesystem storage and uses the authenticated content endpoint.

### Module responsibilities

| Module | Responsibility |
|---|---|
| `auth` | Registration, login/logout, current principal and session lifecycle |
| `user` | User profile and roles; admin provisioning policy |
| `document` | Catalog, metadata, upload orchestration, publication and access policy |
| `annotation` | Text/region/page notes, anchors, versioned mutation and private review |
| `bookmark` / `readingprogress` | P1 personal study state |
| `admin` | Shared document administration and audit events |
| `storage` | Local/R2 adapters, signing and storage cleanup |
| `security` / `common` | Authentication configuration, resource access helpers, error handling |

Controllers handle HTTP and validated DTOs; services enforce domain rules and transactions; repositories handle persistence; storage adapters handle file I/O. Do not expose JPA entities directly. Keep dependencies directed and avoid circular module references.

## Backend project structure

```text
studymark-backend/
├── .github/workflows/
│   ├── ci.yml
│   └── deploy.yml
├── docs/
│   ├── REQUIREMENTS.md
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── API.md
│   ├── SECURITY.md
│   ├── DEVELOPMENT_PLAN.md
│   ├── DEPLOYMENT.md
│   ├── TESTING.md
│   ├── RUNBOOK.md
│   └── adr/
├── src/main/java/com/studymark/
│   ├── StudymarkBackendApplication.java
│   ├── auth/
│   ├── user/
│   ├── document/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/
│   │   └── dto/
│   ├── annotation/
│   ├── bookmark/
│   ├── readingprogress/
│   ├── admin/
│   ├── storage/
│   │   ├── DocumentStorage.java
│   │   ├── LocalDocumentStorage.java
│   │   └── R2DocumentStorage.java
│   ├── security/
│   ├── config/
│   └── common/exception/
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   ├── application-test.properties
│   ├── application-prod.properties
│   └── db/migration/
├── src/test/java/com/studymark/
├── src/test/resources/
├── Dockerfile
├── compose.yml
├── .dockerignore
├── .gitignore
├── .env.example
├── mvnw / mvnw.cmd
├── pom.xml
└── README.md
```

Create packages when implementing their features; avoid empty architectural scaffolding. Keep the frontend a separate deployable and preserve its existing route/API structure where possible.

## PDF storage and lifecycle

### Storage decision

Use a private R2 Standard bucket in production, with separate credentials/buckets for production and non-production. During local development, use a directory outside source control, e.g. `C:\studymark-storage\`. Never place uploads under `src/main/resources`, in the application JAR, on a public static route or in Git.

Suggested keys: `personal/{ownerUuid}/{documentUuid}.pdf` and `shared/{documentUuid}.pdf`. Generate keys exclusively on the backend. Do not use the supplied filename as a path. Prevent traversal in the local adapter by resolving and verifying paths beneath the configured root.

```java
// Illustrative contract; adapt to streaming, range and metadata needs.
public interface DocumentStorage {
    void store(String key, InputStream content, long sizeBytes);
    InputStream retrieve(String key);
    void delete(String key);
}
```

Select `LocalDocumentStorage` or `R2DocumentStorage` using Spring Profiles. Keep URL signing and provider-specific capabilities behind the storage boundary. Local retrieval requires a protected endpoint with range handling; R2 can serve signed GET requests directly.

### Upload workflow (P0)

1. Authenticate user and check rate limit, quota and permitted upload scope.
2. Accept multipart upload with a bounded request size; stage in a controlled temporary file, not an unbounded heap buffer.
3. Validate PDF signature and parse with PDFBox; reject encrypted, malformed or oversized documents, excessive page counts and prohibited content under the defined security policy. Compute SHA-256.
4. Allocate document UUID and storage key; reserve quota or serialize quota checks to avoid concurrent over-allocation.
5. Write validated PDF to private storage. Commit metadata as accessible only after the storage operation succeeds; publish shared documents as drafts initially.
6. On metadata commit failure, remove the uploaded object or record it for cleanup; reconcile incomplete uploads after crashes. External object I/O is not atomic with a database transaction.
7. Return document metadata and remove temporary files even on failure.

### Read workflow

1. Reader calls the document content or access endpoint using an authenticated session.
2. Backend verifies ownership or shared publication, and confirms storage availability.
3. In production, return a short-lived signed GET URL (proposed initial TTL: 5 minutes) via an agreed API contract. Local profile streams bytes from the authorized endpoint.
4. PDF.js requests the bytes or ranges; configure R2 CORS to allow only intended frontend origins and required GET/HEAD/Range behavior, with appropriate exposed response headers.
5. Refresh an expired URL by reauthorizing through the backend; never persist a signed URL as durable metadata.

Presigned URLs are bearer capabilities. Once issued, they cannot be individually revoked through ordinary application authorization; an unpublished shared document may remain readable via an already-issued URL until expiry. Previously downloaded bytes cannot be recalled. If immediate revocation is required, proxy each range request through an authorized service instead. Do not make the bucket public or log signed URLs.

### Delete workflow

For owner deletion, remove application access and commit associated metadata deletion plus a cleanup job in one database transaction. A bounded retry worker deletes bytes idempotently and records success; an operator can inspect failures. Reconcile orphan objects periodically. Shared unpublish/archive revokes future authorization without destroying the document bytes or private annotations. Quota usage must reflect the chosen policy for pending deletions and incomplete uploads.

## Annotation and synchronization design

The reader must treat PDFs as immutable source documents and annotations as separate records. React's `PdfAnchorAdapter` converts PDF.js viewport coordinates to a versioned page-relative representation and back. Never persist raw CSS pixels or DOM node IDs as stable anchors.

```json
{
  "schemaVersion": 1,
  "documentContentVersion": 1,
  "pageNumber": 12,
  "rects": [
    { "x": 0.14, "y": 0.31, "width": 0.71, "height": 0.024 },
    { "x": 0.14, "y": 0.338, "width": 0.22, "height": 0.024 }
  ],
  "quote": {
    "exact": "HashMap uses hashing to determine where entries are stored.",
    "prefix": "In Java, ",
    "suffix": " Collisions may occur."
  }
}
```

Specify normalized coordinates in a stable unrotated page reference frame; test crop boxes and rotation transforms. All rectangles must have finite values, positive dimensions and valid bounds. A region uses the same geometry model without a required text quote. Limit anchor payload size and rectangle count; validate page/content versions and sanitize note presentation in the frontend.

Cross-device synchronization means reading committed server state on reopen, not real-time collaboration. Send a `rowVersion` for updates; on `409 VERSION_CONFLICT`, reload the latest server version and give the user a way to reconcile unsaved changes. Show `Saving…` until server success, `Saved` afterward, and retry/error feedback on failure. Debounce autosave only if needed and avoid concurrent writes to the same note.

## Scaling and future roadmap

| Stage | Trigger | Evolution |
|---|---|---|
| Demo | Small test audience | Single container, managed database, R2, essential tests and monitoring |
| Early product | Cold starts, memory pressure or reliability requirements | Always-on hosting, measured sizing, backup/restore, stronger support/security policies |
| Growth | Sustained load, pool pressure or slow queries | Tune indexes/pagination, pool sizes, scale application instances using shared sessions, improve metrics |
| Heavy PDF workloads | Parsing consumes API resources | Consider separate bounded worker/job system, not speculative microservices |
| Device experience | Validated demand and core workflow stability | PWA comfort modes, monochrome UI, low refresh/no animations, BOOX/E Ink testing, opt-in offline reading |
| Scanned materials | Demand and processing capacity justify it | OCRmyPDF/Tesseract worker, preserve original and processed versions, version-specific anchors, job states and security checks |
| Advanced study tools | Validated user need | Evaluate AI/RAG or additional workflows as separate product decisions |

Do not add Redis, Kafka, Kubernetes, a search engine or a distributed architecture until measurements or concrete product requirements justify the operational overhead.

### Product validation

The differentiator is a student workflow combining shared materials, personal uploads and durable private study annotations. It is a hypothesis, not proven product-market fit. Interview 5–10 potential users, observe real study sessions, and track upload-to-first-annotation conversion, seven-day return usage, reopened annotations and failed saves without collecting unnecessary private content.

## Decision records

See [ADR index](adr/README.md) for rationale and alternatives. The backend is a modular monolith; PostgreSQL is authoritative for metadata and authorization; object storage contains immutable source PDFs. For database constraints see [DATABASE.md](DATABASE.md); for deployment see [DEPLOYMENT.md](DEPLOYMENT.md).
