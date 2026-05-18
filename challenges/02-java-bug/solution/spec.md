# Spec: CKT-3 — Fix NullPointerException in OrderService

## Summary

`OrderService.processOrder()` throws `NullPointerException` when called with an `Order` that has no `shipmentAddress`. The NPE propagates as a 500 response. The fix adds a null guard that converts this into a predictable `IllegalArgumentException`, which the controller catches and maps to a 400.

## Root Cause Analysis

**File:** `OrderService.java:20`  
**Code:** `String city = order.getShipmentAddress().getCity();`  
**Cause:** `getShipmentAddress()` returns `null` when the field is omitted in the request body. Calling `.getCity()` on `null` throws `NullPointerException`.

**Why it reaches production:** No `@Valid` annotation on the controller method, and no explicit null check in the service — the code assumes `shipmentAddress` is always present.

## Fix Strategy

1. In `OrderService.processOrder()`, add a guard before accessing `shipmentAddress`:
   ```java
   if (order.getShipmentAddress() == null) {
       throw new IllegalArgumentException("shipmentAddress is required");
   }
   ```
2. In `OrderController.createOrder()`, catch `IllegalArgumentException` and return 400:
   ```java
   } catch (IllegalArgumentException e) {
       return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
   }
   ```

## Test Plan

| Test | Type | Why |
|------|------|-----|
| Null `shipmentAddress` throws `IllegalArgumentException` with correct message | Unit (service) | Regression for the bug |
| Null `shipmentAddress` never calls `orderRepository.save()` | Unit (service) | Guard against partial saves |
| Valid order processes successfully | Unit (service) | Non-regression |
| POST /orders with null address returns 400 with error body | Unit (controller WebMvcTest) | End-to-end validation |

## Acceptance Checklist

- [ ] `processOrder(null address)` throws `IllegalArgumentException`, not `NullPointerException`
- [ ] `POST /orders` without `shipmentAddress` returns 400 `{ "error": "shipmentAddress is required" }`
- [ ] Regression test added and passing
- [ ] `POST /orders` with valid address still returns 201
