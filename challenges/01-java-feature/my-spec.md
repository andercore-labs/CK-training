# Spec: CKT-2 — Add paginated GET /users endpoint to user-management service

**Jira:** https://impetusde.atlassian.net/browse/CKT-2
**Type:** Feature (Story, 5 points)
**Stack:** Java 21, Spring Boot 3.2.5, Spring Data JPA
**Branch:** `feature/CKT-2-paginated-users` off `origin/main`

> Note: `GITHUB_DEFAULT_BASE=dev` in kitchen.env, but this repo only has `main`. The training README says "PR opened against `main`" — so `main` is the base.

## Summary

Replace the unbounded `GET /users` (returns all users in one response) with a paginated endpoint that accepts `page` and `size` query params and returns content plus pagination metadata. Caps `size` at 100 to bound memory and response time.

## Current State

- `GET /users` is served by `UserController.getAllUsers()` (`src/main/java/com/andercore/usermgmt/controller/UserController.java:25`) which returns `List<User>` from `UserService.getAllUsers()` (`src/main/java/com/andercore/usermgmt/service/UserService.java:21`).
- `UserService.getAllUsers()` calls `userRepository.findAll()` — loads every row.
- `UserRepository extends JpaRepository<User, Long>` — already inherits `Page<User> findAll(Pageable)` for free; no repository changes needed.
- `GET /users/{id}` (`UserController.getUser`) and `User` entity are unchanged.
- Existing tests in `UserControllerTest.java` cover `/users/{id}` only; pagination test slots are present as TODO comments.

## Target State

- `GET /users?page={p}&size={s}` returns a `PageResult<User>` JSON body with `content`, `totalElements`, `totalPages`, `currentPage`.
- Defaults: `page=0`, `size=20`. Cap: `size <= 100`; `size > 100` returns HTTP 400 with a descriptive error body.
- Validation lives in the **service layer** (`UserService.getPage`), not the controller — keeps the controller a thin HTTP adapter and makes the rule testable without MockMvc.
- `GET /users/{id}` behaviour unchanged.

## Implementation Plan

1. **`src/main/java/com/andercore/usermgmt/dto/PageResult.java`** *(new)* — Add immutable response DTO:
   - Java `record PageResult<T>(List<T> content, long totalElements, int totalPages, int currentPage)`.
   - Factory `static <T> PageResult<T> from(Page<T> page)` mapping `org.springframework.data.domain.Page` to the wire shape.
   - Why a DTO instead of returning `Page<T>` directly: Spring's `Page` serialises with `pageable`, `sort`, `first`, `last`, `numberOfElements`, etc. — the AC only wants four fields. A record locks the contract.

2. **`src/main/java/com/andercore/usermgmt/service/UserService.java`** — Add `getPage(int page, int size)`:
   - Validate: `if (size < 1 || size > 100) throw new IllegalArgumentException("size must be between 1 and 100")`.
   - Validate: `if (page < 0) throw new IllegalArgumentException("page must be >= 0")`.
   - Call `userRepository.findAll(PageRequest.of(page, size))` → `Page<User>`.
   - Return `PageResult.from(page)`.
   - Keep `getAllUsers()` removed (no callers after the controller change).

3. **`src/main/java/com/andercore/usermgmt/controller/UserController.java`** — Replace `getAllUsers()` with `getUsers(...)`:
   - Signature: `@GetMapping public PageResult<User> getUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size)`.
   - Delegate to `userService.getPage(page, size)`.
   - Remove the `import java.util.List;` if unused.

4. **`src/main/java/com/andercore/usermgmt/controller/ApiExceptionHandler.java`** *(new)* — `@RestControllerAdvice` mapping `IllegalArgumentException` → HTTP 400:
   - Returns `ResponseEntity<Map<String, String>>` with body `{"error": ex.getMessage()}`.
   - Scope to this controller package so it does not silently catch other 400 cases globally.

## API Contract

**Request:**
```
GET /users?page=0&size=20
```

**Response 200:**
```json
{
  "content": [
    { "id": 1, "email": "alice@example.com", "fullName": "Alice", "status": "ACTIVE", "createdAt": "2026-01-15T10:30:00" }
  ],
  "totalElements": 137,
  "totalPages": 7,
  "currentPage": 0
}
```

**Response 400 (size > 100):**
```json
{ "error": "size must be between 1 and 100" }
```

**Unchanged:** `GET /users/{id}` → 200 with `User` body or 404.

## Test Plan

All tests in `src/test/java/com/andercore/usermgmt/controller/UserControllerTest.java` using `@WebMvcTest(UserController.class)` + `@MockBean UserService`.

| Test case | Type | What it verifies |
|-----------|------|-----------------|
| `getUsers_defaultParams_returnsPagedResponseWithMetadata` | @WebMvcTest | `GET /users` → 200, body has `content` array + `totalElements`, `totalPages`, `currentPage`; service called with `page=0, size=20` |
| `getUsers_customParams_passesThroughToService` | @WebMvcTest | `GET /users?page=2&size=50` → service called with `2, 50` |
| `getUsers_sizeOver100_returns400` | @WebMvcTest | `GET /users?size=101` → 400, body contains `"error"` field; service throws `IllegalArgumentException` |
| `getUsers_pageBeyondData_returnsEmptyContent` | @WebMvcTest | `GET /users?page=999` → 200, `content` is `[]`, `totalPages` reflects real count |
| `getUser_existingId_returns200` | @WebMvcTest (existing) | Regression — single-user lookup still works |
| `getUser_unknownId_returns404` | @WebMvcTest (existing) | Regression — 404 still returned |

Service-layer unit test (no Spring context) in `src/test/java/com/andercore/usermgmt/service/UserServiceTest.java` *(new file)*:

| Test case | Type | What it verifies |
|-----------|------|-----------------|
| `getPage_validParams_returnsPageResult` | Unit (Mockito) | Mocks `UserRepository.findAll(Pageable)` → returns `Page<User>`; asserts mapping to `PageResult` fields |
| `getPage_sizeZero_throws` | Unit | Boundary: `size=0` rejected |
| `getPage_sizeOver100_throws` | Unit | Boundary: `size=101` rejected with expected message |
| `getPage_negativePage_throws` | Unit | Boundary: `page=-1` rejected |

## Acceptance Checklist

From CKT-2:

- [ ] `GET /users?page=0&size=20` returns `{ content, totalElements, totalPages, currentPage }`
- [ ] Defaults work: `GET /users` behaves as `page=0, size=20`
- [ ] `GET /users?size=101` returns 400
- [ ] `GET /users/{id}` still works (regression test green)
- [ ] Unit tests cover pagination logic and edge cases (empty page, last page, oversized size)
- [ ] `./mvnw test` passes with no failures
- [ ] PR opened against `main` linking CKT-2

## Validation Commands

```bash
cd challenges/01-java-feature
./mvnw test
./mvnw spring-boot:run &
curl -s 'http://localhost:8080/users?page=0&size=20' | jq '. | {keys, totalPages, currentPage}'
curl -s -o /dev/null -w '%{http_code}\n' 'http://localhost:8080/users?size=101'   # expect 400
curl -s -o /dev/null -w '%{http_code}\n' 'http://localhost:8080/users/1'           # expect 200 or 404
```

## Notes

- **No new dependencies.** `spring-boot-starter-data-jpa` already provides `Page`, `Pageable`, `PageRequest`.
- **Why validate in service, not via `@Validated`/`@Max`:** the CHALLENGE.md explicitly states the validation rule belongs to the service. This also lets us unit-test the rule without a Spring context.
- **Why a `PageResult<T>` record rather than returning Spring's `Page<T>`:** the AC fixes the exact four fields. Returning `Page<T>` directly leaks Spring serialisation defaults (`pageable.sort`, `first`, `last`, …) into the public contract, which then becomes hard to change.
- **`getAllUsers()` is removed**, not deprecated — there are no external callers in this codebase, and the AC explicitly replaces the endpoint.
- **Sort order is unspecified** by the AC; relying on JPA's natural order is acceptable for this story. If a follow-up needs stable ordering across pages, add `Sort.by("id").ascending()` to the `PageRequest`.
