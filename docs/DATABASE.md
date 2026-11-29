# StudyMark — Database Design

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Database design

PostgreSQL is the source of truth for accounts, metadata, authorization and study state. PDFs are not stored as database BLOBs. Use UUID identifiers, `timestamptz` UTC timestamps, foreign keys, unique constraints, explicit checks and Flyway migrations.

```mermaid
erDiagram
    USERS ||--o{ DOCUMENTS : uploads
    USERS ||--o{ ANNOTATIONS : owns
    DOCUMENTS ||--o{ ANNOTATIONS : contains
    USERS ||--o{ BOOKMARKS : owns
    DOCUMENTS ||--o{ BOOKMARKS : references
    USERS ||--o{ READING_PROGRESS : owns
    DOCUMENTS ||--o{ READING_PROGRESS : tracks
```

### Logical schema (not executable SQL)

| Table | Key fields |
|---|---|
| `users` | `id`, normalized unique `email`, `password_hash`, `display_name`, `role`, timestamps |
| `documents` | `id`, `uploaded_by`, `title`, `scope`, `status`, `storage_key` (unique), `original_filename`, `mime_type`, `size_bytes`, `sha256`, `page_count`, `content_version`, timestamps |
| `annotations` | `id`, `user_id`, `document_id`, `document_content_version`, `type`, `page_number`, `selected_text`, `anchor_json` (JSONB), `color`, `note_text`, `row_version`, timestamps |
| `bookmarks` (P1) | `id`, `user_id`, `document_id`, `page_number`, optional `label`, timestamps |
| `reading_progress` (P1) | `(user_id, document_id)` composite PK, `last_page`, `updated_at` |
| Spring Session tables | Framework-compatible JDBC session and session-attribute tables managed via migrations |
| `storage_cleanup_jobs` (proposed) | `id`, `storage_key`, `action`, `state`, `attempts`, `next_attempt_at`, `last_error_code`, timestamps |
| `audit_events` (proposed) | `id`, actor ID, action, resource ID, result, timestamp; no sensitive contents |

### Invariants and indexes

- `PERSONAL` documents are owned by their uploader, with `ACTIVE` lifecycle status; `SHARED` documents follow `DRAFT → PUBLISHED → DRAFT` or `ARCHIVED`. Storage availability/deletion state should be separate from publication status if needed.
- `HIGHLIGHT` requires selected text, color and valid geometry; `REGION` requires a valid rectangle and permits optional note/color; `PAGE_NOTE` requires note text and page number. Final enum names must match `API.md`.
- Annotation ownership is independent of document uploader. Annotation versions refer to immutable document bytes. Page numbers must be between 1 and `page_count`.
- Use `@Version` or equivalent for annotation optimistic locking; return a conflict rather than silently overwriting another device's edit.
- Proposed indexes: `documents(scope,status,created_at DESC)`, `documents(uploaded_by,created_at DESC)`, `annotations(user_id,document_id,page_number)`, `annotations(user_id,updated_at DESC)` for review, and cleanup job `(state,next_attempt_at)`.
- Personal deletion cascades related annotations/bookmarks/progress in the database; retain a durable cleanup record until object removal succeeds. Shared unpublication does not delete user annotations. Hard deletion of shared material is a separate, explicit policy decision.
- Keep `spring.jpa.hibernate.ddl-auto=validate` outside disposable tests. Flyway owns the deployed schema, including session tables.

## Migration sequence (proposed)

| Migration | Scope | Gate |
|---|---|---|
| V1 | Users, uniqueness and role constraints | Registration persistence |
| V2 | Spring Session JDBC schema matching selected library | Login and logout |
| V3 | Documents, storage availability and cleanup jobs | Personal upload/read/delete |
| V4 | Annotations, version/anchor fields and indexes | Private annotation CRUD |
| V5+ | Audit events and approved P1 features | Relevant feature acceptance tests |

Do not edit an already applied migration. Add a new migration, test upgrade from prior schema and verify a clean installation. Keep schema migrations and data changes backward-compatible during releases.

## Transaction boundaries

Reserve quota in a short transaction with a per-user lock; persist a durable pending-upload record before object writes. Perform bounded object I/O outside the database transaction; finalize availability in a second transaction. Recover stale pending uploads with an idempotent reconciliation job. In deletion, make metadata inaccessible and enqueue cleanup atomically. Avoid holding database locks while calling R2.

See [Architecture](ARCHITECTURE.md) for storage flow and [Testing](TESTING.md) for PostgreSQL integration checks. This schema is logical, not executable DDL; inspect the real repository before assigning migration numbers.
