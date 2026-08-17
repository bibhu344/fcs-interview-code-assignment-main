# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
Yes. The code currently mixes Active Record (Store), repository-based Panache
(Product), and a ports-and-adapters approach (Warehouse). All three can work,
but using them together increases the learning cost and makes transaction,
validation, and testing conventions inconsistent.

I would standardize new and business-critical code on repositories behind
domain ports, as Warehouse already attempts to do. REST resources should map
HTTP requests and responses, use cases should own business rules, and adapters
should own persistence/integration details. I would migrate Store and Product
incrementally instead of doing a large rewrite. I would also introduce a
consistent exception-to-HTTP mapping, database constraints for invariants that
must survive concurrency, and an outbox for reliable legacy synchronization.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Contract-first OpenAPI provides a reviewable API contract, generated server and
client types, consistent documentation, and early detection of breaking
changes. Its costs are generator configuration, generated-code debugging, and
the risk of awkward types or annotations when the specification is vague.

Code-first endpoints are fast for a small internal API and keep navigation
simple, but documentation can drift, different teams may model errors and
pagination differently, and consumers cannot safely generate clients until the
implementation is published.

For an API used across team boundaries I would choose contract-first OpenAPI,
validate the spec in CI, and keep generated files out of hand-written domain
logic. For a small private endpoint I would accept code-first, but still
generate and publish its OpenAPI document and test it for compatibility.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would prioritize by business risk. First, fast unit tests cover warehouse
rules: duplicate code, unknown location, warehouse count, aggregate capacity,
stock versus capacity, replacement stock equality, and archive history. Next,
repository integration tests verify active-only queries, persistence mappings,
and archive/create behavior in a real test database. A smaller set of REST tests
then verifies status codes, payloads, and transaction boundaries. One focused
test must prove the legacy gateway is called after a successful commit and is
not called after rollback.

I would avoid duplicating every rule at every layer. The test pyramid should
have many domain tests, fewer persistence/API tests, and only a few end-to-end
flows. CI should run unit and integration tests on each change, publish coverage
and mutation-test trends for critical rules, and require a regression test for
each production defect. Coverage is a signal rather than a target: assertions
on important behavior and boundary cases matter more than line percentage.
```
