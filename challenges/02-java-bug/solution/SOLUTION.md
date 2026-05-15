# Solution Guide: CKT-3 — Fix NullPointerException in OrderService

## The Fix (One Line)

In `OrderService.processOrder()`, add before line 20:

```java
if (order.getShipmentAddress() == null) {
    throw new IllegalArgumentException("shipmentAddress is required");
}
```

In `OrderController.createOrder()`, wrap the service call in try/catch:

```java
} catch (IllegalArgumentException e) {
    return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
}
```

## Why This Approach

- The guard lives in the **service** — business validation belongs there, not in the controller
- We throw `IllegalArgumentException` — a standard, unchecked Java exception that clearly signals a caller error
- The controller is responsible for HTTP mapping — it catches the exception and converts to 400
- This keeps service code free of HTTP / Spring concerns

## Kitchen Skills Invoked

```
1. /plan:planning-recipe                → Generated spec.md including root cause analysis
2. /java-services:production-code-recipe → Wrote the null guard and controller catch block
3. /java-services:test-code-recipe       → Wrote the 3 regression tests
4. /workflows:github-recipe              → Branch, commit, PR
```

## Common Mistakes

- Adding `@NotNull` to the `Order.shipmentAddress` field with `@Valid` on the controller — this works but bypasses service-layer validation and hides the logic from unit tests
- Returning 500 with a friendlier message instead of 400 — this is still wrong; 400 is the correct status for invalid input
- Not adding a test that verifies `orderRepository.save()` is never called — partial saves are a data-integrity risk
