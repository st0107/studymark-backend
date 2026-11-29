# ADR 0004 — Session-based authentication

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Proposed

## Context

Browser clients need secure authentication across same-site but cross-origin frontend/API hosts.

## Decision

Use Spring Security and Spring Session JDBC, host-only secure HTTP-only cookies, CSRF protection and exact-origin credentialed CORS.

## Alternatives considered

JWT bearer tokens add token lifecycle and revocation design; in-memory sessions are lost on restart.

## Consequences and trade-offs

Server-side revocation and shared sessions; database session overhead and CSRF/CORS complexity. Verify frontend contract.

## Verification and review

See [related design](../SECURITY.md). Revisit if requirements, costs, security or measured load change. No implementation is implied by this record.
