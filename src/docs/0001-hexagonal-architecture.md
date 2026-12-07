# ADR-0001: Hexagonal architecture with a pure domain

## Status
Accepted

## Context
The gym system has real business rules: class capacity, no overbooking, one active
reservation per member and class, idempotent cancellations, orders that cannot change
once paid. These rules must be testable without a database and must not depend on
framework or persistence details. The project is also a learning and portfolio project,
so it should show the complete version of the pattern.

## Decision
We use hexagonal architecture (ports and adapters):

- `domain`: entities, value objects and business rules. Plain Java, no Spring or JPA.
- `application`: one use case per action (`port/in`), output ports for what the business
  needs (`port/out`), and application services that orchestrate.
- `infrastructure`: input adapters (REST controllers) and output adapters (JPA persistence).

Dependencies always point inward. Output port interfaces live in `application`, not in
`infrastructure`. The domain model is separate from the JPA model, with mappers in between.
Use cases are interfaces, one per action (`ReserveSpotUseCase`, `CancelReservationUseCase`).

## Consequences
- Domain and application logic are tested without Spring or a database (milliseconds).
- Persistence can change without touching the domain: the switch from MongoDB to
  PostgreSQL only affected persistence adapters (see ADR-0002).
- More classes: domain models, JPA entities, DTOs and mappers for each concept.
- Mappers and value objects require explicit conversions at the boundaries
  (`new Capacity(...)` going in, `.value()` going out).
- Not worth it for simple CRUD modules; reserved for areas with business rules.
