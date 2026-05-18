# Spec: CKT-2 — Add paginated GET /users endpoint

## Summary

Replace the unbounded `GET /users` list endpoint with a paginated version that accepts `page` and `size` query parameters and returns results alongside metadata. Prevents memory pressure as the users table grows.

## Current State

- `UserService.getAllUsers()` — returns `List<User>` via `userRepository.findAll()` (no pagination)
- `UserController.GET /users` — returns `List<User>` directly; no query params accepted
- `UserRepository` — extends `JpaRepository<User, Long>`; `findAll(Pageable)` available but unused

## Target State

- New `PageResult<T>` record in `model/` wrapping Spring's `Page` fields
- `UserService.getPage(int page, int size)` — validates `size ≤ 100`, delegates to `userRepository.findAll(PageRequest.of(page, size))`
- `UserController.GET /users` — accepts `page` (default 0) and `size` (default 20), returns `ResponseEntity<PageResult<User>>`
- `GET /users/{id}` untouched

## Implementation Plan

1. **`src/main/java/com/andercore/usermgmt/model/PageResult.java`** — Create generic record:
   ```java
   public record PageResult<T>(
       List<T> content,
       long totalElements,
       int totalPages,
       int currentPage
   ) {}
   ```
   Maps from Spring's `Page<T>`: `content`, `totalElements`, `totalPages`, `number`.

2. **`src/main/java/com/andercore/usermgmt/service/UserService.java`** — Add `getPage(int page, int size)`:
   - Throws `IllegalArgumentException("size must not exceed 100")` when `size > 100`
   - Calls `userRepository.findAll(PageRequest.of(page, size))`
   - Returns `new PageResult<>(page.getContent(), page.getTotalElements(), page.getTotalPages(), page.getNumber())`
   - Keep `getAllUsers()` removed (replaced); `getUserById` untouched

3. **`src/main/java/com/andercore/usermgmt/controller/UserController.java`** — Update `GET /users`:
   - Replace `getAllUsers()` handler with `getUsers(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size)`
   - Returns `ResponseEntity<PageResult<User>>`
   - Add `@ExceptionHandler(IllegalArgumentException.class)` returning `ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()))`

4. **`src/test/java/com/andercore/usermgmt/controller/UserControllerTest.java`** — Add three tests per TODO comments.

5. Run `./mvnw test` — all tests pass.

## API Contract

**Request:**
```
GET /users?page=0&size=20
```
Both params are optional. Defaults: `page=0`, `size=20`.

**Response 200:**
```json
{
  "content": [
    { "id": 1, "email": "alice@example.com", "fullName": "Alice", "status": "ACTIVE", "createdAt": "..." }
  ],
  "totalElements": 42,
  "totalPages": 3,
  "currentPage": 0
}
```

**Response 400:**
```json
{ "error": "size must not exceed 100" }
```

## Test Plan

| Test case | Class | What it verifies |
|-----------|-------|-----------------|
| `getUsers_defaultParams_returnsPaginatedResponse` | `UserControllerTest` | `GET /users?page=0&size=20` returns 200 with `content`, `totalElements`, `totalPages`, `currentPage` |
| `getUsers_sizeExceedsMax_returns400` | `UserControllerTest` | `GET /users?size=101` returns 400 with error message |
| `getUsers_outOfRangePage_returnsEmptyContent` | `UserControllerTest` | `GET /users?page=999` returns 200 with empty `content` and correct `totalPages` |

## Acceptance Checklist

- [ ] `GET /users?page=0&size=20` returns `{ content, totalElements, totalPages, currentPage }`
- [ ] `GET /users?size=101` returns 400
- [ ] `GET /users/{id}` still works unchanged
- [ ] Unit tests cover all three cases above
- [ ] `./mvnw test` passes with no failures
- [ ] PR opened against `main`
