# Spec: CKT-2 — Paginated GET /users Endpoint

## Summary

Add pagination to the `GET /users` endpoint in the user-management service. The current implementation returns all users in a single response, which causes memory pressure and slow response times as the dataset grows. This spec describes the API contract, implementation steps, and test plan.

## Current State

- `GET /users` calls `userService.getAllUsers()` which calls `userRepository.findAll()` — no pagination
- `UserService` has no pagination logic
- `UserRepository` only extends `JpaRepository<User, Long>` (pagination is inherited but unused)

## Target State

- `GET /users?page=0&size=20` returns a JSON object with `content`, `totalElements`, `totalPages`, `currentPage`
- `size > 100` returns 400 with `{ "error": "size must not exceed 100" }`
- Existing `GET /users/{id}` endpoint is unchanged
- `UserService.getPage(int page, int size)` encapsulates all pagination logic

## Implementation Plan

1. Add `PageResult<T>` record to `UserService` with fields: `content`, `totalElements`, `totalPages`, `currentPage`
2. Add `getPage(int page, int size)` to `UserService`:
   - Validate `size <= 100`, throw `IllegalArgumentException` if not
   - Call `userRepository.findAll(PageRequest.of(page, size))`
   - Map `Page<User>` to `PageResult<User>` and return
3. Update `UserController.getAllUsers()`:
   - Add `@RequestParam(defaultValue="0") int page` and `@RequestParam(defaultValue="20") int size`
   - Call `userService.getPage(page, size)` and return the result
   - Catch `IllegalArgumentException` → 400 with error body
4. Remove `getAllUsers()` from `UserService` (no longer needed)
5. Add tests (see Test Plan below)

## API Contract

**Request:**
```
GET /users?page=0&size=20
```

| Param | Type | Default | Constraints |
|-------|------|---------|-------------|
| page  | int  | 0       | >= 0        |
| size  | int  | 20      | 1–100       |

**Response 200:**
```json
{
  "content": [ { "id": 1, "email": "...", "fullName": "...", "status": "...", "createdAt": "..." } ],
  "totalElements": 42,
  "totalPages": 3,
  "currentPage": 0
}
```

**Response 400 (size > 100):**
```json
{ "error": "size must not exceed 100" }
```

## Test Plan

| Test | Type | Why |
|------|------|-----|
| Default params return paginated response with metadata | Unit (WebMvcTest) | Happy path |
| `size=101` returns 400 with error message | Unit | Validation boundary |
| Empty dataset returns empty `content` and `totalElements=0` | Unit | Edge case |
| `page=999` on small dataset returns empty content with correct `totalPages` | Unit | Last-page behaviour |
| Existing `GET /users/{id}` still returns 200 | Unit | Non-regression |

## Acceptance Checklist

- [ ] GET /users accepts `page` (default 0) and `size` (default 20)
- [ ] Response includes `content`, `totalElements`, `totalPages`, `currentPage`
- [ ] Returns 400 if `size > 100`
- [ ] Unit tests cover all scenarios above
- [ ] Existing `GET /users/{id}` endpoint is unbroken
