# Assessment Solution Guide

## What the assessment expects

The `java-assignment` checks practical Java/Quarkus design skills: completing
missing behavior, placing business rules in use cases, using persistence through
a port, respecting transaction boundaries, returning sensible HTTP errors, and
adding focused tests. `case-study` checks how clearly technical choices connect
to financial and operational value.

## Implemented must-have scope

1. **Location:** `LocationGateway` resolves a known identifier and safely returns
   `null` for a missing or blank identifier.
2. **Store:** create/update events are captured in the transaction and observed
   with `TransactionPhase.AFTER_SUCCESS`. Therefore the legacy call happens only
   after commit and never after rollback. The event contains a snapshot rather
   than a managed JPA entity.
3. **Warehouse persistence:** active warehouses are listed/found; create maps the
   domain model to the database entity; archive updates `archivedAt` instead of
   deleting history. Both business-unit code and numeric database ID are accepted
   by the get/archive endpoint because the starter API and its test use different
   terminology.
4. **Create rules:** required fields, unique active business-unit code, existing
   location, non-negative values, stock not exceeding capacity, per-location
   warehouse count, and aggregate location capacity.
5. **Replace rules:** the active warehouse must exist, the path/body code must
   agree, stock must match, the new capacity must accommodate stock, and location
   constraints are evaluated while excluding the warehouse being replaced. The
   old row is archived and a new row is inserted in one REST transaction.
6. **Archive:** the warehouse remains in the database for audit/history but is
   excluded from active reads.

The optional Product/Store/Warehouse association bonus is intentionally not
implemented. A complete and well-tested must-have submission is preferable to
expanding the data model under a time-box without an agreed API or migration.

## How to run

Requirements: JDK 17+ and Docker (Quarkus Dev Services starts PostgreSQL for
development/tests).

```bash
cd java-assignment
./mvnw test
./mvnw quarkus:dev
```

Open `http://localhost:8080/index.html` or call the `/warehouse`, `/store`, and
`/product` endpoints.

## Points to explain in the interview

- `AFTER_SUCCESS` meets the literal after-commit requirement. For production
  reliability, use a transactional outbox because a downstream failure after
  commit cannot roll back the database.
- Archiving and replacement preserve history; the reused business-unit code is
  not a safe immutable database identity for historical cost facts.
- Use cases depend on ports, not Panache or JAX-RS. HTTP translation remains in
  the adapter.
- Aggregate validations should also be protected against concurrent requests
  with locking/serializable transactions or database-backed constraints.
- The seed row `MWH.001` has capacity 100 at `ZWOLLE-001`, while that location's
  configured maximum is 40. This is inconsistent starter data and should be
  clarified or corrected before relying on it for a replacement test.

## API examples

Create:

```bash
curl -X POST http://localhost:8080/warehouse \
  -H 'Content-Type: application/json' \
  -d '{"businessUnitCode":"MWH.100","location":"AMSTERDAM-002","capacity":40,"stock":10}'
```

Replace (stock must remain 10 in this example):

```bash
curl -X POST http://localhost:8080/warehouse/MWH.100/replacement \
  -H 'Content-Type: application/json' \
  -d '{"businessUnitCode":"MWH.100","location":"AMSTERDAM-001","capacity":60,"stock":10}'
```

Archive:

```bash
curl -X DELETE http://localhost:8080/warehouse/MWH.100
```
