# ADR 0003 — Cloudflare R2 PDF storage

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Accepted preference

## Context

Private PDFs can be large and frequently reread; initial storage costs should remain low.

## Decision

Use local filesystem in dev and a private R2 Standard bucket in production via AWS SDK v2 and a storage interface. Issue short-lived signed GET URLs after authorization.

## Alternatives considered

S3, GCS and Azure are viable future providers; self-hosted storage adds operations; public buckets violate privacy.

## Consequences and trade-offs

Low initial cost and S3-compatible integration; signed URLs remain valid until expiry and cross-store failures need cleanup. Free tier is not a spending cap.

## Verification and review

See [related design](../ARCHITECTURE.md). Revisit if requirements, costs, security or measured load change. No implementation is implied by this record.
