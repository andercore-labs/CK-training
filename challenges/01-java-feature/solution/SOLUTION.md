# Solution Guide: CKT-2 — Paginated GET /users

## What Changed

| File | Change |
|------|--------|
| `UserService.java` | Added `PageResult<T>` record + `getPage(int, int)` method with size validation |
| `UserController.java` | Updated `GET /users` to accept `page`/`size` params, returns `PageResult` |
| `UserControllerTest.java` | Added 3 new test cases covering pagination, 400 validation, and empty response |

## Key Design Decisions

- `PageResult<T>` is a Java record defined inside `UserService` — keeps the pagination contract close to the logic that produces it
- Size validation happens in the service layer, not the controller — business rules belong in services
- Controller catches `IllegalArgumentException` and maps to 400 — keeps service free of HTTP concerns
- `PageRequest.of(page, size)` from Spring Data JPA handles all the SQL `LIMIT`/`OFFSET` logic

## Kitchen Skills Invoked

```
1. /plan:planning-recipe         → Generated spec.md from the Jira ticket
2. /java-services:production-code-recipe  → Wrote UserService.getPage() and UserController update
3. /java-services:test-code-recipe        → Wrote the 4 new @WebMvcTest test cases
4. /workflows:github-recipe               → Created branch, committed, opened PR
```

## Common Mistakes to Avoid

- Do not put the `findAll(Pageable)` call in the controller — Spring Data pagination is a service concern
- Do not return `Page<User>` directly from the controller — serialises Spring internals; use a custom record
- Do not forget the `defaultValue` on `@RequestParam` — without it, missing params cause 400 before your code runs
