# StudyMark — Operations Runbook

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Planning baseline — implementation not verified

## Observability and disaster recovery

Expose only narrowly scoped health information publicly (e.g. `/actuator/health` without sensitive details); secure other Actuator endpoints. Track HTTP latency/status by route, auth failures, upload counts/bytes, PDF parsing errors, annotation conflicts, pending cleanup jobs, R2 request/storage usage, database connections, JVM heap and restarts. Logs use request IDs and structured fields; no passwords, tokens, signed URLs, annotation text or PDF contents.

Use external uptime checks primarily to detect failures, not to circumvent free hosting idle restrictions. Configure alert routing and a response runbook. Review usage and cost periodically, especially after launch.

Backup plan (proposed): scheduled encrypted `pg_dump` backups stored in separately protected storage, plus provider restore capability if available. Document access permissions, retention and restore steps. Database backup alone does not recover deleted PDF objects; establish a consistent object backup/retention strategy and verify that restored metadata references recoverable objects. Avoid retaining deleted personal data indefinitely; document backup expiry. Define and test RPO/RTO before promising production recovery targets.

## Incident response

1. Record symptom, timestamp, affected environment and request IDs; check hosting status and recent deployments.
2. If a privacy or security incident is suspected, suspend affected access and protect logs without copying private content. Rotate compromised credentials and follow applicable notification obligations.
3. Mitigate using a tested rollback or disable the affected feature; do not delete production data to troubleshoot.
4. Verify health and representative user journeys; document cause, impact, corrective actions and recovery evidence.

| Symptom | First checks | Recovery approach |
|---|---|---|
| API unavailable | Host logs, health endpoint, memory, port, DB | Fix configuration or redeploy prior healthy artifact |
| Database unavailable | Connection URL, TLS, pool, provider status | Restore connectivity; avoid destructive migration changes |
| PDF fails to load | Access policy, URL expiry, R2 CORS/Range, object key | Reauthorize, repair config, reconcile missing object |
| Annotation save fails | Response code, validation, version conflict | Retain client input, resolve conflict or retry |
| Storage cleanup backlog | Job attempts, credentials, R2 availability | Repair cause; replay idempotently, verify object removal |
| Unexpected costs | R2 usage, quotas, uploads, requests, hosting bills | Restrict abuse/uploads; review actual meter before raising quotas |
| TLS/DNS failure | Provider target, records, certificate status | Restore verified records; preserve unrelated services |

## Backup and restore rehearsal (proposed)

Use authenticated `pg_dump` in custom format and encrypted storage with defined access and expiry. Restore with `pg_restore` into an isolated database, not over the live database. Verify schema, user/document relations and representative annotations. Restore corresponding private object versions from the approved backup process and validate checksums. Test application access with synthetic users before any production cutover. RPO/RTO, schedule, retention, alert recipients and actual restore command parameters are open until infrastructure is provisioned. Never include passwords in command history or this runbook.

## Rollback

Locate the prior healthy image digest in deployment records; check schema compatibility, redeploy through the provider, verify health, login, document access and annotation persistence. If migration is incompatible, follow the tested recovery plan rather than automatically reversing data changes.

See [Deployment](DEPLOYMENT.md) and [Security](SECURITY.md). This is a draft runbook; validate every procedure on actual infrastructure before relying on it.
