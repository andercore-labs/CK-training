# Spec: CKT-3 — NullPointerException in OrderService when processing orders with missing shipment address

## Summary

`OrderService.processOrder()` throws an unhandled `NullPointerException` at line 47 when the incoming order has no `shipmentAddress`, causing a 500 response. The fix adds an explicit null guard at the service boundary and returns a structured 400 Bad Request instead.

## Current State

`OrderService.java:47` dereferences `order.getShipmentAddress()` without a null check. When `POST /orders` is called with a payload that omits `shipmentAddress`, the NPE propagates uncaught and Spring returns a generic 500.

## Root Cause Analysis

- **File:** `src/main/java/com/andercore/orders/service/OrderService.java`, line 47
- **Cause:** `order.getShipmentAddress().getStreet()` (or similar chain) is called without guarding against a null `shipmentAddress`
- **Why it reaches line 47:** No `@Valid` + `@NotNull` constraint on the `Order` request body in the controller, so the null value passes validation and enters the service layer

## Fix Strategy

Minimal two-step change:

1. Add `@NotNull` to the `shipmentAddress` field on the `OrderRequest` DTO and `@Valid` to the controller method parameter — Spring MVC will return 400 automatically before the service is called.
2. Remove (or guard) the raw dereference at line 47 as a defensive fallback.

No new abstractions, no exception handler class needed — Bean Validation + `@Valid` is the idiomatic Spring Boot approach.

## Relevant Files

| File | Change |
|------|--------|
| `src/main/java/com/andercore/orders/model/OrderRequest.java` | Add `@NotNull` to `shipmentAddress` field |
| `src/main/java/com/andercore/orders/controller/OrderController.java` | Add `@Valid` to `@RequestBody OrderRequest` parameter |
| `src/main/java/com/andercore/orders/service/OrderService.java` | Add null guard at line 47 (defensive) |
| `src/test/java/com/andercore/orders/service/OrderServiceTest.java` | Add regression test for null `shipmentAddress` |

## Implementation Plan

1. **`src/main/java/com/andercore/orders/model/OrderRequest.java`** — Annotate `shipmentAddress`:
   - Add `@NotNull(message = "shipmentAddress is required")` to the field
   - Import `jakarta.validation.constraints.NotNull`

2. **`src/main/java/com/andercore/orders/controller/OrderController.java`** — Enable validation:
   - Add `@Valid` before `@RequestBody OrderRequest` in `createOrder()` method
   - Spring Boot's default `MethodArgumentNotValidException` handler returns 400 with field errors

3. **`src/main/java/com/andercore/orders/service/OrderService.java`** — Defensive guard at line 47:
   - Add early null check: `if (order.getShipmentAddress() == null) throw new IllegalArgumentException("shipmentAddress is required");`
   - Prevents NPE if service is ever called outside the controller

4. **`src/test/java/com/andercore/orders/service/OrderServiceTest.java`** — Regression test:
   - Add `processOrder_throwsOnNullShipmentAddress()` test
   - Assert `IllegalArgumentException` is thrown with the expected message

## Test Plan

| Test case | Type | What it verifies |
|-----------|------|-----------------|
| `POST /orders` with valid `shipmentAddress` | Integration | Happy path still works |
| `POST /orders` without `shipmentAddress` | Integration | Returns 400 with `{ "error": "shipmentAddress is required" }` |
| `processOrder(order with null shipmentAddress)` | Unit | Service throws `IllegalArgumentException` — regression guard |

## Acceptance Checklist

- [ ] `POST /orders` without `shipmentAddress` returns `400 Bad Request`
- [ ] Response body contains `{ "error": "shipmentAddress is required" }`
- [ ] No `NullPointerException` in logs
- [ ] Regression unit test added and passing
- [ ] `./mvnw test` passes with no failures
- [ ] PR opened and linked to CKT-3
