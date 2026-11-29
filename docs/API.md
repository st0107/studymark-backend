# StudyMark — REST API Contract

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Draft API v1 — frontend compatibility review required

## REST API design

Production base URL (proposed): `https://api-studymark.stdev.online/api/v1`.

The table below is a consolidated endpoint inventory, a proposed v1 contract; no backend API documentation existed before this suite. Inventory actual frontend mock requests and any frontend contract before coding; reconcile paths, request fields, response envelopes, pagination and error codes; do not silently break the existing UI.

| Method | Path (relative to `/api/v1`) | Access | Purpose |
|---|---|---|---|
| GET | `/auth/csrf` | Guest/authenticated | Obtain CSRF token, subject to selected implementation |
| POST | `/auth/register` | Guest | Register USER |
| POST | `/auth/login` | Guest | Create session |
| GET | `/auth/me` | Authenticated | Current user |
| POST | `/auth/logout` | Authenticated | Invalidate session |
| GET | `/documents?scope=SHARED&page=0&size=20` | Authenticated | Published shared library |
| GET | `/documents?scope=PERSONAL&page=0&size=20` | Authenticated | Own personal library |
| POST | `/documents` | Authenticated | Multipart personal upload |
| GET | `/documents/{id}` | Authorized | Metadata |
| GET | `/documents/{id}/content` | Authorized | Protected stream or agreed redirect to signed URL |
| GET | `/documents/{id}/access` | Authorized | Proposed signed-URL JSON alternative; use only if contract requires it |
| DELETE | `/documents/{id}` | Personal owner | Revoke access and schedule removal |
| GET | `/documents/{id}/annotations` | Authorized | Own annotations on document |
| POST | `/documents/{id}/annotations` | Authorized | Create annotation |
| PATCH | `/annotations/{id}` | Owner + document access | Edit with optimistic version check |
| DELETE | `/annotations/{id}` | Owner + document access | Delete annotation |
| GET | `/annotations` | Authenticated | P1 cross-document private review |
| GET/PUT | `/documents/{id}/reading-progress` | Authorized | P1 progress retrieval/upsert |
| GET/POST | `/documents/{id}/bookmarks` | Authorized | P1 list/create bookmark |
| DELETE | `/bookmarks/{id}` | Owner + document access | P1 delete bookmark |
| GET/POST | `/admin/documents` | Admin | List/create shared draft |
| PATCH | `/admin/documents/{id}/publication` | Admin | Publish/unpublish/archive |

### Example annotation creation

```http
POST /api/v1/documents/{documentId}/annotations
Content-Type: application/json
```

```json
{
  "type": "HIGHLIGHT",
  "pageNumber": 12,
  "selectedText": "HashMap uses hashing to determine where entries are stored.",
  "color": "#FFE066",
  "noteText": "Revise collision handling.",
  "anchor": {
    "schemaVersion": 1,
    "documentContentVersion": 1,
    "pageNumber": 12,
    "rects": [{"x": 0.14, "y": 0.31, "width": 0.71, "height": 0.024}]
  }
}
```

### Error contract (proposed RFC 9457-style response)

```json
{
  "type": "about:blank",
  "title": "Document not found",
  "status": 404,
  "code": "DOCUMENT_NOT_FOUND",
  "detail": "The requested document is unavailable.",
  "requestId": "a-generated-request-id"
}
```

Use `400` for invalid input, `401` for unauthenticated requests, `403` for disallowed actions, `404` for inaccessible or nonexistent private resources, `409` for version conflict, `413` for oversized requests, `415` for unsupported media type, `422` for invalid PDF content, `429` for rate limits and generic `5xx` responses for unexpected failures. Final codes must match the frontend contract. Bound page size, sort fields, query lengths and payload sizes. Use `201` for successful creation and `204` for successful no-body mutations where appropriate. Add request idempotency for retried uploads/creates if necessary.

## Contract decisions to resolve before implementation

- Choose one documented content-access response per environment; do not expose storage keys. A proposed JSON shape for `/documents/{id}/access` is `{ "url": "<temporary signed URL>", "expiresAt": "<UTC timestamp>" }`. Do not persist or log the URL.
- Agree on registration/login DTO names, CSRF token response/header, session response and pagination envelope with the actual React client.
- Define multipart field names, title length, annotation note limits, color palette, filtering and sort allowlist.
- Define status codes and idempotency semantics for retried deletes, uploads and annotation creates.
- Define whether access expiry triggers automatic reader refresh.

## Contract verification

Maintain Springdoc OpenAPI definitions alongside implemented controllers; test request/response shapes against the frontend and update this document when a contract is deliberately changed. The examples above are design examples, not verified live responses.

See [Requirements](REQUIREMENTS.md), [Security](SECURITY.md) and [Database](DATABASE.md).
