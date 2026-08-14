# FairShare — Settlement Platform

A Splitwise-style shared-expense platform built as an **event-driven microservice system**.
It splits group expenses, tracks who owes whom, **minimizes the number of transfers** needed to
settle up using a constraint solver, runs payments through a **choreography saga**, and fans out
notifications in real time.

> Portfolio project demonstrating distributed-systems patterns in Java/Spring: transactional
> outbox, choreography saga, idempotent consumers, constraint optimization (OR-Tools), and
> Testcontainers end-to-end testing.

[![CI](https://github.com/iremkvkpnr/fairshare-settlement-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/iremkvkpnr/fairshare-settlement-platform/actions/workflows/ci.yml)

---

## Highlights

- **4 microservices**, database-per-service, communicating over **Apache Kafka** (KRaft, no ZooKeeper).
- **Transactional outbox** with ack-before-publish relay — no lost or phantom events.
- **Choreography saga** for settlements: request → confirm/reject/expire, every step **idempotent**.
- **OR-Tools CP-SAT** solver reduces settlement transfers (the NP-hard *minimum cash flow* problem),
  with a greedy fallback so the endpoint is always available.
- **Testcontainers** end-to-end test on real Postgres + Kafka + Redis; **GitHub Actions** CI.
- One command to run everything: `docker compose up --build`.

---

## Architecture

```mermaid
flowchart LR
    client([Client])

    subgraph services [Microservices]
        expense[expense-service :8081]
        settlement[settlement-service :8082]
        optimization[optimization-service :8083]
        notification[notification-service :8084]
    end

    subgraph infra [Infrastructure]
        kafka[(Kafka)]
        exdb[(expense-postgres)]
        stdb[(settlement-postgres)]
        nodb[(notification-postgres)]
        redis[(Redis)]
    end

    client -->|REST| expense
    client -->|REST| settlement
    client -->|REST| optimization

    expense --- exdb
    settlement --- stdb
    notification --- nodb
    expense --- redis

    expense -->|expense-events| kafka
    settlement -->|settlement-events| kafka
    kafka -->|settlement-events| expense
    kafka -->|expense + settlement events| notification
    settlement -->|HTTP /api/optimize| optimization
    expense -->|HTTP /api/optimize| optimization
```

| Service | Port | Responsibility | Store |
|---------|------|----------------|-------|
| `expense-service` | 8081 | Groups, members, expenses, split calculation, netted balances, outbox | PostgreSQL + Redis |
| `settlement-service` | 8082 | Settlement saga, state machine, expiry job | PostgreSQL |
| `optimization-service` | 8083 | Minimum-transfer optimization (OR-Tools CP-SAT) | stateless |
| `notification-service` | 8084 | Event-driven notifications, reminder cascade | PostgreSQL |
| `frontend` | 3000 | Next.js web UI — dashboard, expense tracking, settlement flow | — |

**Tech:** Java 21 · Spring Boot 3.3 · Apache Kafka · PostgreSQL 16 · Redis 7 · OR-Tools ·
Next.js 15 · Tailwind CSS · shadcn/ui · Flyway · Maven multi-module · JUnit 5 · Testcontainers · Docker Compose.

---

## The settlement saga

Settlements use **choreography** — no central orchestrator; services react to events.

```mermaid
sequenceDiagram
    participant Ali as Ali (payer)
    participant SS as settlement-service
    participant K as Kafka
    participant ES as expense-service
    participant NS as notification-service

    Ali->>SS: POST /settlements {to: Ayşe, amount: 50}
    SS->>SS: Settlement(PENDING) + outbox
    SS-->>K: SettlementRequested
    K-->>NS: SettlementRequested
    NS->>NS: notify Ayşe + schedule 24h/44h reminders

    Note over SS,NS: Ayşe confirms within 48h
    Ali->>SS: POST /settlements/{id}/confirm
    SS->>SS: Settlement(CONFIRMED) + outbox
    SS-->>K: SettlementConfirmed
    K-->>ES: SettlementConfirmed
    ES->>ES: reduce balance (idempotent via processed_settlements)
    K-->>NS: SettlementConfirmed
    NS->>NS: notify Ali + cancel reminders
```

- **Alternate paths:** reject (`REJECTED`) or no response in 48h (`EXPIRED`, via a scheduled job).
- **Idempotency:** `expense-service` records each applied `settlementId` in `processed_settlements`;
  a redelivered `SettlementConfirmed` never double-reduces a balance.
- **No dual-write:** every event is written to an **outbox** in the same transaction as the state
  change, then relayed to Kafka only after the broker acks.

---

## OR-Tools debt optimization

Five people paying for shared things can rack up many pairwise debts that mostly cancel out.
`optimization-service` computes the **minimum set of transfers** that settles everyone.

**Before — 5 transfers:**

```
ali → ayse 50   ali → mehmet 30   ayse → mehmet 20   mehmet → zeynep 40   zeynep → ali 25
```

**After — 3 transfers (40% fewer):**

```
ali → ayse 30   ali → mehmet 10   ali → zeynep 15
```

This is the NP-hard *minimum cash flow* problem — greedy matching isn't always optimal.
It's modelled as a **CP-SAT program**: integer per-pair transfer variables with linked activity
indicators, flow-conservation constraints, and an objective that minimizes the number of active
transfers. Full write-up in [docs/optimization-explained.md](docs/optimization-explained.md).

```bash
curl -s localhost:8083/api/optimize -H 'Content-Type: application/json' -d '{
  "debts": [
    {"from":"ali","to":"ayse","amount":50.00},
    {"from":"ali","to":"mehmet","amount":30.00},
    {"from":"ayse","to":"mehmet","amount":20.00},
    {"from":"mehmet","to":"zeynep","amount":40.00},
    {"from":"zeynep","to":"ali","amount":25.00}
  ]
}'
# -> {"originalTransferCount":5,"optimizedTransferCount":3,"savings":"40%","solver":"CP-SAT", ...}
```

---

## Running it

**Prerequisites:** Docker + Docker Compose. (For local builds/tests: JDK 21; a Maven wrapper is included.)

```bash
docker compose up --build
```

This starts Kafka, three PostgreSQL databases, Redis and all four services. `expense-service`
seeds a demo group (*Ev Arkadaşları* — Ali, Ayşe, Mehmet, Zeynep) with a few expenses on first run.

Swagger UI per service: `http://localhost:8081/swagger-ui.html` (and 8082 / 8083 / 8084).

### API walkthrough

```bash
# Create a group (creator becomes the first member)
curl -s localhost:8081/api/groups -H 'Content-Type: application/json' -d '{
  "name":"Trip","currency":"TRY",
  "createdBy":"11111111-1111-1111-1111-111111111111","createdByDisplayName":"Ali"
}'

# Add a member
curl -s localhost:8081/api/groups/<GROUP_ID>/members -H 'Content-Type: application/json' -d '{
  "userId":"22222222-2222-2222-2222-222222222222","displayName":"Ayşe"
}'

# Add an expense (equal split)
curl -s localhost:8081/api/groups/<GROUP_ID>/expenses -H 'Content-Type: application/json' -d '{
  "payerId":"11111111-1111-1111-1111-111111111111","amount":100.00,
  "description":"Dinner","splitType":"EQUAL",
  "participantIds":["11111111-1111-1111-1111-111111111111","22222222-2222-2222-2222-222222222222"]
}'

# See who owes whom
curl -s localhost:8081/api/groups/<GROUP_ID>/balances

# See the minimal transfer plan (calls optimization-service)
curl -s localhost:8081/api/groups/<GROUP_ID>/balances/optimized

# Request a settlement, then confirm it
curl -s localhost:8082/api/groups/<GROUP_ID>/settlements -H 'Content-Type: application/json' -d '{
  "fromUserId":"22222222-2222-2222-2222-222222222222",
  "toUserId":"11111111-1111-1111-1111-111111111111","amount":50.00
}'
curl -s -X POST "localhost:8082/api/settlements/<SETTLEMENT_ID>/confirm?userId=11111111-1111-1111-1111-111111111111"
```

---

## Testing

```bash
./mvnw test        # unit tests + Testcontainers e2e (needs Docker running)
```

- **Unit tests:** split strategies, balance netting, outbox relay, settlement state machine,
  idempotent consumer, CP-SAT vs greedy correctness, reminder scheduling/cancellation.
- **Integration (`FullFlowIntegrationTest`):** real Postgres + Kafka + Redis via Testcontainers —
  add an expense, then emit `SettlementConfirmed` **twice** and assert the debt clears exactly once.

### Load test

```bash
BASE_URL=http://localhost:8081 k6 run load/fairshare-load-test.js
```

Ramps to 100 concurrent users adding expenses, asserts `<1%` errors and `p95 < 800ms`, and checks
that total owed equals total received (balance consistency).

---

## Design decisions & trade-offs

- **Microservices, database-per-service.** Expense, settlement and notification have different
  lifecycles and scaling needs; each owns its schema and communicates only via events.
- **Choreography over orchestration.** For a linear settlement flow, choreography keeps services
  decoupled — no orchestrator to become a bottleneck or single point of failure.
- **Transactional outbox.** Avoids the dual-write problem: state change and event are one DB
  transaction; the relay publishes with ack-before-publish and preserves ordering on failure.
- **Idempotent consumers.** Kafka is at-least-once, so the balance updater dedupes on `settlementId`.
- **Directed netted balances.** One canonical row per ordered pair keeps reads simple and the
  "who owes whom" view accurate without recomputation.
- **CP-SAT with a greedy fallback.** Optimality where it matters, availability always.
- **Integer cents in the solver.** Exact arithmetic — no floating-point drift in money math.

See [DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md) for the v2 roadmap.

---

## Project layout

```
fairshare-platform/
├── common-events/          # shared event records, topic names, enums
├── expense-service/        # groups, expenses, balances, outbox, Redis cache
├── settlement-service/     # settlement saga, state machine, expiry job
├── optimization-service/   # OR-Tools CP-SAT minimum-transfer solver
├── notification-service/   # event fan-out, reminder cascade
├── frontend/               # Next.js 15 + Tailwind + shadcn/ui web app
├── docker-compose.yml
├── load/                   # k6 load test
└── docs/                   # optimization deep-dive
```
