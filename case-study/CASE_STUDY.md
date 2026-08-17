# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

I would first agree on the cost model: cost centers, ownership, accounting
period, currency, tax, and whether allocation is based on units, pallet-days,
labor hours, distance, floor space, or activity. Shared transport and overhead
need transparent allocation rules and effective dates; otherwise reports will
not reconcile when volumes change. Inventory valuation, returns, damaged goods,
late invoices, and inter-warehouse transfers also need explicit treatment.

I would ask which source is authoritative for each cost, what granularity and
latency Finance needs, how corrections are posted, and how totals reconcile to
the general ledger. Every imported amount should retain source, period,
warehouse/store, allocation rule version, and an immutable audit trail. Useful
controls include balanced postings, duplicate detection, exception queues, and
monthly reconciliation with Finance.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**

I would baseline cost per order/unit, on-time delivery, picking accuracy,
inventory turns, utilization, and return rate by location. Candidate strategies
include demand-based inventory placement, shipment consolidation, route and
carrier optimization, labor scheduling, slotting fast-moving products,
reducing split shipments, energy efficiency, and renegotiating suppliers.

Initiatives should be ranked by verified annual saving, implementation cost,
risk, time to value, and effect on service-level objectives. I would pilot one
region or warehouse, compare it with a control group, and set guardrails for
delivery time, damage, availability, and employee safety. Only measured net
savings should be scaled; savings estimates must include transition and
technology costs and avoid simply moving costs to Stores or customers.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**

Integration removes manual re-entry and allows operational decisions to use
current, reconciled actuals. I would identify systems of record, required
latency, posting semantics, account/cost-center mappings, close-period rules,
volume, and Finance's reconciliation requirements before selecting APIs,
events, or scheduled batches.

For real-time flow I would use durable events with stable identifiers,
idempotent consumers, schema versioning, retries with backoff, and a dead-letter
and replay process. The transactional outbox pattern prevents a database commit
from being lost before publication. Encryption, least-privilege access,
segregation of duties, audit logs, monitoring for lag/failures, and end-to-end
reconciliation totals are essential. Real-time dashboards can be updated from
events, while financial posting may remain controlled and period-aware.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**

Forecasting supports capacity, labor, inventory, transport contracts, and cash
planning before demand arrives. The model should combine historical volumes
and costs with seasonality, promotions, product mix, inflation, wage and fuel
rates, supplier terms, lead times, warehouse openings/replacements, and service
targets. Data should be available at a useful warehouse/store and weekly/monthly
grain without pretending that highly uncertain forecasts are exact.

I would provide baseline, optimistic, and stress scenarios with confidence
ranges and driver-based what-if inputs. Actual-versus-budget variance should
separate price, volume, mix, and efficiency effects. Forecast versions,
assumptions, approvals, and manual overrides need an audit trail. Accuracy
metrics such as bias and weighted absolute percentage error should be reviewed
by horizon and location, with scheduled retraining and overrides for known
one-off events.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**

Replacement must be treated as a lifecycle event, not an update that erases the
old Warehouse. The old unit needs an archive timestamp and immutable linkage to
its historical labor, inventory, transport, overhead, commitments, depreciation,
and exceptional closure costs. The new unit can reuse the Business Unit Code
for operational continuity, but cost facts should reference an internal
warehouse version/identity and effective dates so pre- and post-replacement
performance remains distinguishable.

I would establish the approved business case: capital expenditure, migration,
inventory transfer, parallel-running, severance/training, expected savings,
ramp-up curve, and contingency. During transition I would track committed,
actual, and forecast spend separately and prevent double allocation between
old and new units. Preserved history supplies the baseline needed to prove the
replacement's return on investment and explains variances; without it, the new
warehouse may appear cheaper simply because old costs were deleted or mixed.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.
