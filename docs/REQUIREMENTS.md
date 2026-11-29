# StudyMark — Product Requirements

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Product vision and current status

StudyMark is a cross-platform digital study workspace that allows students to read, organize and annotate PDFs while maintaining a private study history across devices. It combines an administrator-published shared study library with each user's personal PDF library.

The primary experience is a browser-based reader on desktop and smartphone. A progressive web application (PWA) and an E Ink-friendly experience, including optimization for devices such as BOOX Go 10.3, form the longer-term direction.

### Product goals

- Make the path from opening a study document to reviewing its highlights and notes simple and reliable.
- Persist text highlights, rectangular region annotations, notes and reading progress without modifying original PDF bytes.
- Allow students to study a common document while keeping their personal annotations independent and private.
- Support a real, maintainable MVP with secure file handling, predictable infrastructure costs and a straightforward scaling path.
- Demonstrate practical production-oriented Java/Spring Boot engineering, not merely CRUD endpoints.

### Current implementation status

| Area | Known status |
|---|---|
| React frontend | Reported ready/publicly deployed; mocked API flows were used. End-to-end integration remains to be verified. |
| Spring Boot backend | Development started; Java 21.0.11 runtime verified in Eclipse. |
| Database, storage, authentication and CI/CD | Planned; completion and deployment not verified. |
| Domain | `stdev.online` already owned; new DNS records and certificates not yet verified. |
| PDF storage decision | Cloudflare R2 Standard accepted as preferred MVP cloud storage. |

## Scope and priorities

**P0** = release-blocking MVP requirement. **P1** = planned enhancement after P0 is stable; may be included in MVP if it is already supported by the frontend and does not delay core security and persistence. **P2** = later roadmap.

| Priority | Scope |
|---|---|
| P0 | Authentication, two libraries, personal PDF upload/read/delete, admin shared publication, stable text highlights, private selection and page notes, rectangular region annotations, annotation CRUD, document isolation, reliable persistence and basic reader navigation. |
| P1 | Reading progress sync, bookmarks, metadata search/filter/sort, cross-document My Highlights review, improved reading comfort, note export as text/Markdown. |
| P2 | E Ink-specific optimization, offline read-only access with explicit privacy controls, OCR, advanced study workflows. |

The original specification treated progress and library organization as P1. They are retained at that priority despite existing frontend features. Region annotations are included in P0 based on the later product description; their API representation must be reconciled with the frontend before implementation.

**Out of MVP:** OCR-based scanned-text selection, AI summaries/chat/RAG, collaborative annotations, public document links, PDF full-text search, modification/export of PDF binaries with embedded annotations, native mobile applications, offline editing, flashcards, payments, marketplaces, organizations/workspaces, real-time collaboration and multi-service architecture.

## Roles and access control

Only two roles exist in the MVP: `ROLE_USER` and `ROLE_ADMIN`. Guests may access registration/login, not documents. Users self-register as `USER`; administrator provisioning is controlled by the operator and never exposed through public registration.

| Action | Guest | Student | Admin |
|---|---:|---:|---:|
| Register or log in | Yes | Yes | Yes |
| Read published shared PDFs | No | Yes | Yes |
| Upload/read/delete own personal PDF | No | Yes | Yes |
| Access someone else's personal PDF | No | No | No |
| Create/read/update/delete own annotations | No | Yes | Yes |
| Access another user's annotations or progress | No | No | No |
| Upload shared draft, publish/unpublish/archive | No | No | Yes |
| Read shared drafts for administration | No | No | Yes |

**Privacy invariant:** A shared PDF may be accessible to all authenticated students, but its annotations, notes, bookmarks and progress belong to the individual user. Administrators do not receive an application-level feature to inspect private user documents or annotations. Storage operator access is a separate operational risk and must be restricted and audited.

The backend derives `userId` from the authenticated principal. Never trust a client-supplied owner, role or storage key. Authorization is checked for every resource access, not just for the UI route.

## Functional requirements

| ID | Priority | Requirement | Acceptance condition |
|---|---|---|---|
| FR-01 | P0 | Authentication | Registration, login, current-user lookup and logout work; unauthorized requests are rejected. |
| FR-02 | P0 | Shared library | Students see only published shared PDFs and cannot alter their source content. |
| FR-03 | P0 | Personal library | Supported PDFs upload to the owner's library; other users cannot list, open or delete them. |
| FR-04 | P0 | PDF reader | Authorized users can navigate pages, zoom and select text where available. |
| FR-05 | P0 | Text highlights | Multiline, color-coded highlights persist at the correct geometry after reload and zoom. |
| FR-06 | P0 | Selection notes | Users create/edit/remove a private note attached to a highlight. Deleting a highlight also deletes its attached note. |
| FR-07 | P0 | Page notes | Users create, edit and delete private notes linked to a page without text selection. |
| FR-08 | P0 | Region annotation | Users select a rectangular diagram/image region, optionally attach a note, and restore its position after resize. |
| FR-09 | P0 | Annotation review | Reader sidebar lists only the current user's annotations; selecting an item navigates to its anchor. |
| FR-10 | P0 | Durable persistence | Saved annotations survive refresh, logout and re-login on another device. Failed saves preserve unsaved input and offer retry. |
| FR-11 | P0 | Admin publication | Admin creates a draft and publishes/unpublishes/archives it; normal users cannot invoke admin APIs. |
| FR-12 | P0 | Revocation | Unpublished content is excluded from student access; retained annotations can be restored on republication. Previously issued signed URLs expire within their configured lifetime. |
| FR-13 | P0 | Personal deletion | Owner deletion removes access and associated private study data; stored bytes are deleted through a reliable retryable workflow. |
| FR-14 | P1 | Reading progress | Last-read page persists per user/document and restores on another device. |
| FR-15 | P1 | Bookmarks | Users create, navigate to and delete private page bookmarks. |
| FR-16 | P1 | Library organization | Paginated metadata search, filters, sorting and optional subject/tag organization. |
| FR-17 | P1 | My Highlights | User reviews their own annotations across currently accessible documents. |
| FR-18 | P1 | Note export | Export own accessible notes as Markdown/text without modifying original PDFs. |
| FR-19 | P1 | Reading comfort | Accessible full-screen/distraction-free reader, warm/sepia theme options and comfortable navigation. |

### Supported documents and limits

| Constraint | Working baseline |
|---|---|
| File format | PDF only; validate actual content, not just filename or MIME type |
| Maximum upload | 25 MB (define exact bytes consistently; proposed 25,000,000 bytes) |
| Maximum pages | 1,000, configurable; supersedes the October specification's 200-page assumption |
| Encrypted/password-protected or malformed PDF | Reject with a clear error |
| Scanned PDF | May be displayed; text selection requires a text layer; region/page notes remain possible |
| Per-user personal storage | Proposed 100 MB; configurable and not yet a finalized product requirement |
| Document content changes | New immutable version/document; never overwrite bytes in place |

The 1,000-page limit must be load-tested against the selected host's memory and processing timeout. Reduce the configurable limit if operational testing requires it.

## Nonfunctional requirements

| Attribute | Design requirement / verification |
|---|---|
| Security | HTTPS, server-side authorization, secure sessions, CSRF protection, bounded upload parsing and least-privilege storage credentials. |
| Reliability | Database commits precede saved feedback; deletion and failed upload cleanup are retryable. |
| Performance | Paginated lists, indexed queries, streamed uploads, lazy page rendering and HTTP Range reads. Benchmark before promising latency or throughput. |
| Availability | Cold starts acceptable for an initial demo; move to always-on hosting for dependable public use. No SLA claimed yet. |
| Scalability | Stateless application instances with shared JDBC sessions; no reliance on persistent container disks in production. |
| Maintainability | Package-by-feature modular monolith, DTOs, documented contracts, migrations and automated tests. |
| Accessibility | Keyboard navigation, visible focus, adequate contrast, labels and documented PDF accessibility limitations. |
| Privacy | Data minimization, access isolation, deletion workflow and no logging of PDF or note contents. |
| Compatibility | Test modern desktop/mobile browsers; E Ink/PWA-specific guarantees only after device testing. |
| Observability | Request IDs, HTTP latency/errors, upload and cleanup metrics, database/pool health and uptime monitoring. |

## Product validation

The student workflow is a hypothesis, not established product-market fit. Interview 5–10 students and measure first-annotation conversion, seven-day return usage and failed saves without collecting private content.

## Related documents

See [Architecture](ARCHITECTURE.md), [API contract](API.md), [Security](SECURITY.md), [Development plan](DEVELOPMENT_PLAN.md) and [Acceptance tests](TESTING.md).
