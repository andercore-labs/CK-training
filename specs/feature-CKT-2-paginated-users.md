# Feature: Add Paginated GET /users Endpoint

## Branching

- **Ticket:** CKT-2
- **Base:** `origin/main` (verified present; `origin/dev` not found)
- **Branch:** `feature/CKT-2-paginated-users`

See `workflows:github-recipe` → `branching.md`.

## Feature Description

Add pagination support to the `GET /users` endpoint in the user-management service. Currently the endpoint returns all users in a single response, causing memory pressure and slow response times as the user table grows. Success is measured by the endpoint returning a bounded subset of users with total count metadata.

## User Story

As an API consumer  
I want `GET /users` to return a paginated subset of users  
So that large user lists do not cause memory pressure or timeout errors

## Problem Statement

`GET /users` loads the full user table into memory and returns it in a single response. With a growing dataset this creates memory pressure and degrades response times. There is no way for clients to request a subset of users.

## Solution Statement

Add `page` and `size` query parameters to `GET /users`. Delegate pagination to Spring Data's `Pageable` abstraction, which maps directly to JPA `LIMIT/OFFSET` queries. Return a `PagedUsersResponse<UserDto>` DTO with `content`, `totalElements`, `totalPages`, and `currentPage` fields. Reject requests where `size > 100` with HTTP 400.

## Relevant Files

### Existing Files to Modify

- `challenges/01-java-feature/src/main/java/com/example/usermanagement/controller/UserController.java` — Add `page` and `size` `@RequestParam` to `getUsers()`, validate `size ≤ 100`, delegate to updated service method
- `challenges/01-java-feature/src/main/java/com/example/usermanagement/service/UserService.java` — Replace or overload `getUsers()` to accept `Pageable`, map `Page<User>` to `PagedUsersResponse<UserDto>`
- `challenges/01-java-feature/src/main/java/com/example/usermanagement/repository/UserRepository.java` — No change required; `JpaRepository.findAll(Pageable)` is inherited

### New Files to Create

- `challenges/01-java-feature/src/main/java/com/example/usermanagement/dto/PagedUsersResponse.java` — Response record wrapping `content`, `totalElements`, `totalPages`, `currentPage`

## Implementation Plan

### Phase 1: Foundation

Create `PagedUsersResponse<T>` as a Java record:
- Fields: `List<T> content`, `long totalElements`, `int totalPages`, `int currentPage`
- No business logic; pure data container

### Phase 2: Core Implementation

- **UserService** — add `getUsers(Pageable pageable)`: call `userRepository.findAll(pageable)`, map each `User` to `UserDto`, construct `PagedUsersResponse` using `page.getContent()`, `page.getTotalElements()`, `page.getTotalPages()`, `page.getNumber()`
- **UserController** — update `getUsers()` signature to accept `@RequestParam(defaultValue = "0") int page` and `@RequestParam(defaultValue = "20") int size`; validate `size ≤ 100` before building `PageRequest.of(page, size)`; return `ResponseEntity<PagedUsersResponse<UserDto>>`; return `ResponseEntity.badRequest()` with message `"size must not exceed 100"` when invalid

### Phase 3: Integration

- Confirm `GET /users` with no params uses page=0, size=20 defaults
- Confirm `GET /users/{id}` mapping is unaffected (no regression)

## Step by Step Tasks

IMPORTANT: Execute every step in order, top to bottom.

### Step 1: Create PagedUsersResponse DTO

- Create `challenges/01-java-feature/src/main/java/com/example/usermanagement/dto/PagedUsersResponse.java`
- Define: `public record PagedUsersResponse<T>(List<T> content, long totalElements, int totalPages, int currentPage) {}`
- **Done when:** `./mvnw -pl challenges/01-java-feature compile` exits 0

### Step 2: Update UserService

- In `UserService.java`, add `public PagedUsersResponse<UserDto> getUsers(Pageable pageable)`
- Call `userRepository.findAll(pageable)`, map each entity to `UserDto`, return `new PagedUsersResponse<>(page.getContent(), page.getTotalElements(), page.getTotalPages(), page.getNumber())`
- **Done when:** a unit test calling the method with `PageRequest.of(0, 20)` returns a non-null `PagedUsersResponse`

### Step 3: Update UserController

- In `UserController.java`, update `getUsers()` to: `public ResponseEntity<?> getUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size)`
- Add guard: `if (size > 100) return ResponseEntity.badRequest().body("size must not exceed 100");`
- Build `PageRequest.of(page, size)`, delegate to `userService.getUsers(pageable)`, return `ResponseEntity.ok(result)`
- **Done when:** `GET /users?size=5` returns 5 users with correct metadata; `GET /users?size=101` returns HTTP 400

### Step 4: Write Unit Tests

- Add tests to `UserServiceTest.java` covering: paged response fields, empty page, last page
- Add tests to `UserControllerTest.java` covering: default params, `size=101` → 400, `GET /users/{id}` unaffected
- **Done when:** all test cases listed in Testing Strategy pass

### Step 5: Run Validation Commands

- Execute every command in Validation Commands
- **Done when:** all commands exit 0

## Testing Strategy

### Unit Tests

**`UserServiceTest.java`**
- `getUsers_returnsPagedResponse` — mock repository returns a page of 3 users; assert `totalElements`, `totalPages`, `currentPage`, and `content` size are correct
- `getUsers_emptyPage_returnsEmptyContent` — repository returns empty page; assert `content` is empty, `totalElements` is 0
- `getUsers_lastPage_returnsPartialContent` — 25 total users, page=1, size=20; assert `content` has 5 items, `totalPages` is 2

**`UserControllerTest.java`**
- `getUsers_defaultParams_returns200` — no query params; assert HTTP 200, `currentPage=0`
- `getUsers_sizeExceedsMax_returns400` — `size=101`; assert HTTP 400 with message `"size must not exceed 100"`
- `getUsers_existingGetByIdNotBroken` — `GET /users/{id}` with valid ID; assert HTTP 200 and single `UserDto`

### Integration Tests

- `GET /users?page=0&size=5` → 200, `content` length 5, `totalElements` matches seeded DB count
- `GET /users?size=101` → 400

### Edge Cases

- `page=0, size=20` (defaults) → first page returned
- Empty table → `content: []`, `totalElements: 0`, `totalPages: 0`, `currentPage: 0`
- `page` beyond `totalPages` → `content: []`, `currentPage` equals requested page
- `size=100` (boundary) → accepted, returns up to 100 results

## Acceptance Criteria

- [ ] `GET /users` accepts optional `page` (default 0) and `size` (default 20, max 100) query params
- [ ] Response shape: `{ content: UserDto[], totalElements: number, totalPages: number, currentPage: number }`
- [ ] `GET /users?size=101` returns HTTP 400
- [ ] Unit tests cover pagination logic and edge cases (empty page, last page)
- [ ] `GET /users/{id}` returns a single user unchanged (no regression)
- [ ] All existing tests pass with zero regressions

## Validation Commands

- `./mvnw -pl challenges/01-java-feature test -Dtest=UserServiceTest,UserControllerTest`
- `./mvnw -pl challenges/01-java-feature test`

## Notes

- `JpaRepository.findAll(Pageable)` returns Spring's `Page<T>`. Map `page.getNumber()` → `currentPage` (0-indexed). Do not expose Spring's raw `Page` object in the response — the AC requires the exact field names above.
- The `size > 100` guard belongs in the controller, not the service — fail fast before any service or DB call.
- `GET /users/{id}` lives in the same controller. Its `@GetMapping("/{id}")` path is unambiguous; adding query params to `@GetMapping` does not affect it.
