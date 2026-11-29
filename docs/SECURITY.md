# StudyMark — Security & Privacy

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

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

## Security and privacy

### Identity and sessions

- Spring Security with server-side sessions; Spring Session JDBC keeps sessions across process restarts and permits horizontal scaling without sticky routing.
- BCrypt password hashing with tuned work factor. Rate-limit login/register, use generic authentication errors, and rotate session ID after authentication.
- Set host-only session cookies on the API host, `HttpOnly`, `Secure` in production and an appropriate `SameSite` policy (proposed `Lax`). Do not broaden cookie `Domain` to all of `stdev.online` unnecessarily.
- Require CSRF tokens on state-changing requests, including session-changing operations. Establish a tested token acquisition/refresh flow; frontend sends credentials and a CSRF header.
- Frontend and API are same-site under HTTPS but cross-origin. Configure explicit allowed origins (`https://studymark.stdev.online` in production), credentialed CORS and narrow headers/methods; no wildcard origins with credentials. Validate requests from unrelated sibling subdomains as well.
- Email verification, password recovery, account deletion and support policies must be designed before unrestricted public registration; they are not claimed as existing features.

### Resource and file security

- Enforce RBAC and ownership at service/query level; UUID secrecy is not authorization. Return generic 404 for another user's private resources.
- Use least-privilege R2 credentials limited to the required bucket. Never expose credentials, session cookies or signed URLs to logs or frontend source.
- Apply PDF parse resource limits and timeouts; do not execute embedded PDF actions or attachments. PDFBox validation alone is not malware scanning. Decide quarantine/scanning policy for public user uploads, and keep PDF.js and PDFBox patched.
- Use safe filenames only for display/download headers, escaping untrusted content; use random keys for persistence. Disable public bucket access.
- Use parameterized queries/JPA, DTO validation, output escaping and security headers; configure CSP for viewer/worker/R2 origins. Do not enable arbitrary remote PDF fetching (SSRF risk).
- Store notes as plain text unless a safely sanitized rich-text feature is explicitly designed.
- Define retention and backup expiry, user data deletion, copyright/takedown and privacy notices before public launch. Only publish materials for which the operator has appropriate rights.

## Threat model and controls

| Threat | Control / verification |
|---|---|
| Broken object-level authorization | Two-user and admin tests on every private endpoint |
| Leaked signed URL | Short TTL, no logging, private bucket; acknowledge expiry window |
| Credential stuffing | Login throttling, generic errors, session rotation |
| Malicious PDF / resource exhaustion | Bounded parsing, upload concurrency limits, quarantine/scanning policy |
| Stored XSS via annotation content | Render as text; sanitize any future rich text |
| CSRF / sibling subdomain abuse | CSRF token, exact origin allowlist and host-only cookie |
| Secret compromise | Least privilege, rotate credentials, revoke affected sessions, review audit logs |

## Release gate

Public sign-up requires verified account recovery/deletion, abuse reporting, upload moderation policy, privacy notice, access-control tests, secure production configuration and documented retention. See [TESTING.md](TESTING.md) and [RUNBOOK.md](RUNBOOK.md).
