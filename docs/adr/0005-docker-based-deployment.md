# ADR 0005 — Docker-based deployment

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Proposed

## Context

Local development, CI and cloud deployment should use reproducible Java 21 builds.

## Decision

Use Docker, Compose locally, GitHub Actions and versioned GHCR images; prefer Render/Neon/Vercel as proposed hosts subject to actual plan compatibility.

## Alternatives considered

Manual JAR deployment is simpler but less reproducible; Kubernetes or self-managed VPS increases operational burden.

## Consequences and trade-offs

Portable builds and artifact rollback; image hosting, memory limits, plan restrictions and database migration compatibility need testing.

## Verification and review

See [related design](../DEPLOYMENT.md). Revisit if requirements, costs, security or measured load change. No implementation is implied by this record.
