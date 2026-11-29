# ADR 0001 — Modular monolith

**Project:** StudyMark | **Revision:** 2.0 | **Date:** 29 November 2026  
**Status:** Baseline

## Context

StudyMark requires a small, maintainable backend with several related domains and limited early traffic.

## Decision

Use one Java 21 / Spring Boot deployable with package-by-feature modules and service-level boundaries.

## Alternatives considered

Microservices add network, data consistency and operational complexity; a single unstructured CRUD package obscures ownership.

## Consequences and trade-offs

Simpler deployment and transactions; independent scaling is limited. Split a module only when measured demand justifies it.

## Verification and review

See [related design](../ARCHITECTURE.md). Revisit if requirements, costs, security or measured load change. No implementation is implied by this record.
