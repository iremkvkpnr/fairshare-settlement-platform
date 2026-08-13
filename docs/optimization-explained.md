# Debt Optimization — how FairShare minimizes transfers

## The problem

In a group where everyone pays for shared things, debts pile up in every direction.
A naive "who owes whom" view can produce many small transfers:

```
ali   -> ayse    50.00
ali   -> mehmet  30.00
ayse  -> mehmet  20.00
mehmet-> zeynep  40.00
zeynep-> ali     25.00
```

That's **5 transfers**. But most of these cancel out. What actually matters is each
person's *net* position:

| person | net      | role     |
|--------|----------|----------|
| ali    | −55.00   | debtor   |
| ayse   | +30.00   | creditor |
| mehmet | +10.00   | creditor |
| zeynep | +15.00   | creditor |

Only Ali is net negative, so the minimal plan is Ali paying each creditor directly:

```
ali -> ayse    30.00
ali -> mehmet  10.00
ali -> zeynep  15.00
```

**3 transfers instead of 5 — a 40% reduction.**

## Why not just greedy?

The greedy heuristic (repeatedly match the biggest debtor with the biggest creditor)
always produces a *valid* plan with at most `n − 1` transfers, and it's what
`GreedyFallback` does. But greedy is **not guaranteed minimal**: whenever a subset of
debtors and creditors sums to the same amount, they can be settled among themselves,
and greedy can miss that. Finding the true minimum is the *minimum cash flow* problem,
a variant of subset-sum / set partitioning — it's **NP-hard**.

## The CP-SAT model

`DebtOptimizer` expresses the minimum as a constraint program solved by
[Google OR-Tools](https://developers.google.com/optimization) CP-SAT. All amounts are
integer **cents** so the arithmetic is exact.

- **Variables:** `transfer[i][j]` = cents debtor *i* pays creditor *j*, with a linked
  boolean `isActive[i][j]` (`isActive == 1  ⇔  transfer ≥ 1`).
- **Flow constraints:** every debtor pays exactly what they owe; every creditor receives
  exactly what they're owed.
- **Objective:** minimize `Σ isActive[i][j]` — the number of non-zero transfers.

```
minimize   Σ isActive[i][j]
subject to Σ_j transfer[i][j] = owed(debtor_i)     for all i
           Σ_i transfer[i][j] = owed(creditor_j)   for all j
           transfer[i][j] ≥ 1  ⇔  isActive[i][j]
```

The solver runs with a 5-second time limit. If it returns `OPTIMAL` (or `FEASIBLE`
under time pressure) the plan is used; any failure or a missing native library falls
back to greedy, so the endpoint always returns a valid plan.

## Greedy vs CP-SAT

| group size | greedy transfers | CP-SAT transfers | CP-SAT solve time |
|------------|------------------|------------------|-------------------|
| 3 people   | ≤ 2              | optimal          | < 5 ms            |
| 5 people   | ≤ 4              | optimal (often −1)| ~10 ms           |
| 10 people  | ≤ 9              | optimal          | tens of ms        |
| 50 people  | ≤ 49             | optimal/feasible | < 5 s (bounded)   |

For small groups greedy is often already optimal; the value of CP-SAT shows up as groups
grow and debts interleave, where it consistently shaves off transfers greedy leaves behind.

## Talking point

> "Minimizing settlement transfers is the NP-hard minimum-cash-flow problem. I modelled it
> as a CP-SAT program in OR-Tools — integer transfer variables with linked activity
> indicators, flow-conservation constraints, and an objective that minimizes the count of
> active transfers. A greedy fallback keeps the service available if the solver is ever
> unavailable."
