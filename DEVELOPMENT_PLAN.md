# Development Plan

FairShare v1 is complete: four microservices, event-driven choreography saga,
OR-Tools debt optimization, reminder cascade, Testcontainers e2e coverage and CI.
This document tracks what shipped and what's next.

## Shipped (v1)

| Phase | Scope | Status |
|-------|-------|--------|
| 1 | Multi-module skeleton, `common-events`, `expense-service` (groups, expenses, 4 split types, netted balances, outbox, Redis cache) | ✅ |
| 2 | `settlement-service` saga (request/confirm/reject/expire), idempotent balance updates in `expense-service` | ✅ |
| 3 | `optimization-service` with OR-Tools CP-SAT + greedy fallback | ✅ |
| 4 | `notification-service`, event fan-out, settlement reminder cascade (0h/24h/44h) | ✅ |
| 5 | Testcontainers e2e, k6 load test, docs, GitHub Actions CI | ✅ |

## Next (v2)

These strengthen the platform but weren't needed for v1:

- [ ] **Multi-currency** — expenses in different currencies with FX conversion at settlement time.
- [ ] **Recurring expenses** — monthly rent/bills auto-split via scheduled Kafka events.
- [ ] **Activity feed** — per-group event-sourced read model of all activity.
- [ ] **Categories & analytics** — spend breakdown by category over time.
- [ ] **Group invites** — join a group via a share link.
- [ ] **Distributed tracing** — Micrometer + OpenTelemetry, trace context propagated across the Kafka hop.
- [ ] **Metrics dashboard** — Prometheus + Grafana for outbox lag, saga latency, solver time.
- [ ] **API gateway + auth** — single entry point, JWT auth, per-user authorization on group membership.

## Known trade-offs carried into v2

- Balances are stored as directed pairwise rows netted on write; a group-level
  materialized net view could speed very large groups.
- The reminder cascade fires on a 1-minute poll; a delay-queue would be more precise at scale.
- `optimization-service` is stateless and called synchronously; results could be cached per
  balance snapshot to avoid re-solving unchanged groups.
