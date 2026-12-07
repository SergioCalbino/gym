# ADR-0003: Pessimistic locking to prevent overbooking

## Status
Accepted

## Context
Reserving a spot reads a gym class, checks capacity in the domain (`reserveSpot()`) and
saves it. Under concurrency, several requests read the same class before any of them
saves it: an integration test with 10 members racing for the last spot of a class with
capacity 1 saved 10 reservations, while the class showed `occupied_spots = 1`. No error
was raised.

The partial unique index on reservations does not help here: it prevents the same member
from reserving twice, but these are different members. A unique index cannot express
"at most N"; the problem is a concurrent modification of the class row.

Cancellation has the same problem in reverse: a double click or simultaneous
cancellations could release spots twice or overwrite each other.

## Decision
Use cases that modify a gym class or a reservation load it with a pessimistic write lock
(`SELECT ... FOR UPDATE`) through a dedicated port method, `findByIdForUpdate`. The lock
lasts until the transaction commits. The business rule stays in the domain
(`reserveSpot()`, `releaseSpot()`, `cancel()`); only the way the row is read changes.

## Consequences
- Concurrent requests on the same class are serialized: with 10 members racing for the
  last spot, 1 reservation is saved and 9 receive `ClassFullException` (409).
- The domain rule remains the single source of truth.
- Requests on the same class wait for each other. Transactions must stay short:
  never call external services (payment gateways, email) inside them.
- Removing `findByIdForUpdate` in favor of `findById` reintroduces overbooking silently.
  The concurrency integration test protects against it.

Alternatives considered:
- Optimistic locking (`@Version`): no waiting, but under high contention for the last
  spot most requests would fail and need retries.
- Conditional update (`UPDATE ... WHERE occupied_spots < capacity`): fastest, but moves
  the business rule from the domain into SQL.
- `SERIALIZABLE` isolation, a queue, or a distributed lock: more complexity than this
  case needs.
