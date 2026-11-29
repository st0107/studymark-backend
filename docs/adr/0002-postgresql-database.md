# ADR 0002 — PostgreSQL database

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Baseline

## Context

Users, document access, annotations and reading state have relational constraints and transactional consistency requirements.

## Decision

Use PostgreSQL with JPA/Hibernate and Flyway; store anchor geometry as JSONB and PDFs separately.

## Alternatives considered

MongoDB is flexible but relational constraints and joins fit this domain; BYTEA increases database storage and backup load.

## Consequences and trade-offs

Strong constraints and transactions; external file I/O requires reconciliation rather than one ACID transaction.

## Verification and review

See [related design](../DATABASE.md). Revisit if requirements, costs, security or measured load change. No implementation is implied by this record.
