# ADR-0002: Use PostgreSQL instead of MongoDB

## Status
Accepted

## Context
The gym domain is relational: members, classes, reservations and orders reference each
other by id, and several business rules span multiple records (no overbooking, one active
reservation per member and class). The project started on MongoDB because it is the
team's daily stack, but most relations were being modeled as references, which keeps
MongoDB's costs (no foreign keys, no cheap joins) without using its strengths (embedding).

## Decision
We use PostgreSQL as the primary database, with Spring Data JPA for access and Flyway
for versioned schema migrations. Hibernate runs with `ddl-auto=validate`: it never
creates or alters tables.

## Consequences
- Foreign keys, `CHECK` constraints and partial unique indexes protect business rules at
  the database level, as a last line of defense behind the domain.
- Row-level locks (`SELECT ... FOR UPDATE`) are available for concurrency control (see ADR-0003).
- Every schema change is a new, immutable Flyway migration (`V1__`, `V2__`...).
  Applied migrations are never edited.
- The team is less familiar with PostgreSQL, JPA relationships and lazy loading than
  with MongoDB.
- Local development needs Docker (`compose.yaml`) and tests use Testcontainers with the
  same PostgreSQL version as the application.
- The domain layer was unaffected by the switch.
