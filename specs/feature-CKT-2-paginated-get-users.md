# Feature: Paginated GET /users Endpoint

## Branching

- **Ticket:** CKT-2
- **Base:** `origin/main` (verified present via `git ls-remote --heads origin main`)
- **Branch:** `feature/CKT-2-paginated-get-users`

See `workflows:github-recipe` → `branching.md` for format + hotfix escape hatch.

## Feature Description

Add pagination support to the `GET /users` endpoint in the user-management service. The current endpoint returns all users in a single response, causing memory pressure and slow response times as data grows. Success is measured by: endpoint accepts `page`/`size` query params, returns a standard paginated envelope, and rejects invalid input with 400.

## User Story

As an API consumer  
I want to retrieve users in pages using `GET /users?page=0&size=20`  
So that I can avoid loading the full user dataset into memory on every request

## Problem Statement

`GET /users` returns all records in one payload. As the user table grows, this causes heap pressure on the service and slow response times for callers. There is no way to page through results today.

## Solution Statement

Extend `UserController.getUsers()` to accept `page` (default 0) and `size` (default 20, max 100) query parameters. Delegate to `UserService.getUsers(Pageable)`, which calls `UserRepository.findAll(Pageable)` — already available via `JpaRepository`. Return a `PagedResponse<User>` DTO. Reject `size > 100` with HTTP 400 before hitting the service layer.

## Relevant Files

### Existing Files to Modify

- `src/main/java/.../controller/UserController.java` — replace `getUsers()` with paginated variant accepting `@RequestParam` page and size; add 400 guard
- `src/main/java/.../service/UserService.java` — add `getUsers(int page, int size): PagedResponse<User>` delegating to repository
- `src/main/java/.../repository/UserRepository.java` — no changes; `JpaRepository.findAll(Pageable)` already provided

### New Files to Create

- `src/main/java/.../dto/PagedResponse.java` — generic response envelope: `content`, `totalElements`, `totalPages`, `currentPage`

## Implementation Plan

### Phase 1: Foundation

Create the `PagedResponse<T>` DTO. No logic, no risk — safe to commit alone.

### Phase 2: Core Implementation

- Add `UserService.getUsers(int page, int size)`: build `PageRequest.of(page, size)`, call `userRepository.findAll(pageable)`, map `Page<User>` → `PagedResponse<User>`
- Add controller method: validate `size <= 100`, delegate to service, return 200

### Phase 3: Integration

- Wire validation error → 400 response (via `@ExceptionHandler` or inline `ResponseEntity`)
- Confirm `GET /users/{id}` path is not affected (no route collision)
- Add unit tests covering all branches

## Step by Step Tasks

IMPORTANT: Execute every step in order, top to bottom.

### Step 1: Create PagedResponse DTO

- Create `src/main/java/.../dto/PagedResponse.java` as a generic record or class with fields: `List<T> content`, `long totalElements`, `int totalPages`, `int currentPage`
- **Done when:** file compiles with `./mvnw compile -q`

### Step 2: Add UserService.getUsers

- In `UserService`, add `public PagedResponse<User> getUsers(int page, int size)`:
  - Build `PageRequest.of(page, size)`
  - Call `userRepository.findAll(pageable)` → `Page<User> result`
  - Return `new PagedResponse<>(result.getContent(), result.getTotalElements(), result.getTotalPages(), result.getNumber())`
- **Done when:** method compiles and `UserServiceTest` (Step 4) passes

### Step 3: Update UserController.getUsers

- Replace (or add alongside) existing `getUsers()` with:
  ```java
  @GetMapping("/users")
  public ResponseEntity<?> getUsers(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
      if (size > 100) {
          return ResponseEntity.badRequest().body("size must be <= 100");
      }
      return ResponseEntity.ok(userService.getUsers(page, size));
  }
  ```
- Verify `GET /users/{id}` mapping is unchanged
- **Done when:** `./mvnw compile -q` passes, no ambiguous mapping errors in logs

### Step 4: Write UserServiceTest

- In `src/test/java/.../service/UserServiceTest.java`, add tests:
  - `getUsers_returnsPagedResponse` — mock repo, assert content + metadata
  - `getUsers_emptyPage_returnsEmptyContent` — mock returns empty Page
  - `getUsers_lastPage_totalPagesCorrect` — mock returns Page with correct totals
- **Done when:** `./mvnw test -pl . -Dtest=UserServiceTest -q` exits 0

### Step 5: Write UserControllerTest

- In `src/test/java/.../controller/UserControllerTest.java`, add tests:
  - `getUsers_defaultParams_returns200` — no params, expect 200 + paginated body
  - `getUsers_customParams_returns200` — `?page=1&size=10`
  - `getUsers_sizeExceedsMax_returns400` — `?size=101`, expect 400
  - `getUsers_byId_stillWorks` — `GET /users/{id}` returns 200 (regression guard)
- **Done when:** `./mvnw test -pl . -Dtest=UserControllerTest -q` exits 0

### Step 6: Run Validation Commands

- Execute every command in Validation Commands
- **Done when:** all commands exit 0

## Testing Strategy

### Unit Tests

`UserServiceTest.java` — 3 cases covering happy path, empty page, last-page metadata  
`UserControllerTest.java` — 4 cases covering default params, custom params, size > 100, regression on `/users/{id}`

### Integration Tests

Not required by ACs; unit tests with mocked repo are sufficient for this ticket.

### Edge Cases

- `size = 100` → valid, returns 200
- `size = 101` → returns 400 before service is called
- `page` beyond last page → Spring returns empty `content`, correct `totalElements`
- Empty user table → `content: []`, `totalElements: 0`, `totalPages: 0`

## Acceptance Criteria

- [ ] `GET /users` accepts optional query params `page` (default 0) and `size` (default 20, max 100)
- [ ] Response matches `{ content: User[], totalElements: number, totalPages: number, currentPage: number }`
- [ ] `GET /users?size=101` returns 400
- [ ] Unit tests cover pagination logic, empty page, and last page
- [ ] `GET /users/{id}` returns correct user (no regression)
- [ ] All existing tests pass with zero regressions

## Validation Commands

- `./mvnw test -pl . -Dtest=UserServiceTest,UserControllerTest -q`
- `./mvnw test -q`

## Notes

`JpaRepository.findAll(Pageable)` is built into Spring Data — no custom query needed. `PageRequest.of(page, size)` is the standard way to build a `Pageable`. The 400 guard belongs in the controller (input validation at the system boundary) rather than the service layer.
