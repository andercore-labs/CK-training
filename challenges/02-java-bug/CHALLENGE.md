# Challenge 02 — Java Bug: NullPointerException in OrderService

**Jira:** [CKT-3](https://impetusde.atlassian.net/browse/CKT-3)  
**Type:** Bug  
**Priority:** High  
**Estimated effort:** 3 story points  
**Stack:** Java 21, Spring Boot 3, Spring Data JPA

---

## Your Task

`OrderService.processOrder()` throws `NullPointerException` when called with an order that has no `shipmentAddress`. This causes a 500 response instead of the expected 400. Your job is to fix it and add a regression test.

---

## Setup

```bash
cd challenges/02-java-bug
./mvnw spring-boot:run
./mvnw test        # existing happy-path test passes; your regression test should also pass after the fix
```

---

## Reproduce the Bug

```bash
# Start the server, then:
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1, "totalAmount": 49.99}'
# Expected: 400 Bad Request
# Actual:   500 Internal Server Error
```

---

## Step-by-Step

### Step 1 — Read the Jira ticket

Open [CKT-3](https://impetusde.atlassian.net/browse/CKT-3). Note the stack trace hint: `OrderService.java:20`.

### Step 2 — Locate the bug

Open `src/main/java/com/andercore/orders/service/OrderService.java` and find line 20. The comment marks the exact location.

### Step 3 — Generate a spec

For bugs, the spec is a root-cause-first document:

```
/plan:planning-recipe
```

Tell it: _"Generate a bug fix spec for CKT-3: NPE in OrderService when shipmentAddress is null"_

The spec should include: root cause, fix strategy, and test plan.

**Compare with:** `solution/spec.md`

### Step 4 — Fix the bug

```
/java-services:production-code-recipe
```

Tell it: _"Fix the NPE as described in my-spec.md"_

Files to modify:
- `OrderService.java` — add null guard before line 20
- `OrderController.java` — catch `IllegalArgumentException` → 400

### Step 5 — Write the regression test

```
/java-services:test-code-recipe
```

Tell it: _"Add a regression test for the null shipmentAddress bug in OrderServiceTest"_

See the commented-out test stub in `src/test/java/.../OrderServiceTest.java` — implement it.

### Step 6 — Verify

```bash
./mvnw test
```

### Step 7 — PR

```
/workflows:github-recipe
```

---

## Acceptance Criteria (from CKT-3)

- [ ] `POST /orders` without `shipmentAddress` returns 400 `{ "error": "shipmentAddress is required" }`
- [ ] `POST /orders` with valid `shipmentAddress` still returns 201
- [ ] `processOrder(null address)` throws `IllegalArgumentException`, not `NullPointerException`
- [ ] Regression test added and passing

---

## Files

| File | Purpose |
|------|---------|
| `src/.../OrderService.java` | Buggy code — NPE on line 20 |
| `src/.../OrderController.java` | No exception handling — bug propagates as 500 |
| `src/.../OrderServiceTest.java` | Happy-path test + commented stub for regression test |
| `solution/spec.md` | Reference root-cause analysis |
| `solution/SOLUTION.md` | Fix explanation |
| `solution/src/` | Full working solution |
