# ADR-0005: Idempotent reservation cancellation with soft delete

## Status
Accepted

## Context
Members cancel reservations from a mobile app. A response can be lost (timeout, network
drop) after the cancellation succeeded, and the app retries automatically; users also
double-click. If a repeated cancellation returned an error, the app would show
"cancellation failed" for a cancellation that actually happened. If it released the spot
again, the class would show fewer occupied spots than real reservations.

## Decision
- The endpoint is `DELETE /reservations/{reservationId}` and returns `204 No Content`.
- Reservations are not removed from the database: they change to status `CANCELLED`
  (soft delete).
- Cancelling an already cancelled reservation returns `204` again without touching
  the class. The service checks the status after loading the reservation with a lock
  (see ADR-0003). The domain rule (`cancel()` throws if already cancelled) stays as a
  guard against incorrect use.
- A non-existing reservation returns `404`.

## Consequences
- Retries and double clicks are safe: the spot is released exactly once.
- `DELETE` is idempotent by HTTP definition, which matches this behavior.
- Cancelled reservations remain available for history and reporting.
- After a `DELETE`, a `GET` of the same reservation (if added) returns it with status
  `CANCELLED` instead of `404`. This is an accepted inconsistency.
- Reconstituting reservations from the database must preserve the stored status
  (`Reservation.restore`); a bug here made cancelled reservations come back as `ACTIVE`.
