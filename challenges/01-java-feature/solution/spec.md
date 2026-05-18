# Feature: paginated GET /users endpoint

## Branching

- **Ticket:** CKT-2
- **Base:** `origin/main` (verified present via `git ls-remote --heads origin main`; this training repo uses `main` as integration — no `dev` branch exists)
- **Branch:** `feature/CKT-2-paginated-users-endpoint`

See `workflows:github-recipe` → `branching.md` for format + hotfix escape hatch.

## Feature Description

Add a paginated `GET /users` endpoint to the user-management service so clients can fetch users in bounded pages instead of receiving the full collection in a single response. Success is measured by:

- The endpoint accepts `page` and `size` query parameters with documented defaults and a hard upper bound on `size`.
- Response payload shape matches the contract in the ticket.
- Memory profile of a `GET /users` call is bounded by `size`, not by total row count.

## User Story

As a client of the user-management service
I want to fetch users in pages of a chosen size
So that I can render large user lists without holding the full collection in memory or waiting for a slow full-table response.

## Problem Statement

`GET /users` currently returns every row in the `users` table in one response. As the dataset grows, the service holds the full result set in memory, response latency climbs, and clients pay the cost even when they only want the first few records. There is no mechanism today for a client to ask for a single page.

## Solution Statement

Replace the existing `GET /users` handler with a paginated implementation backed by Spring Data's `Pageable` / `Page<T>` abstractions. `UserRepository` already extends `JpaRepository`, so `findAll(Pageable)` is available without repository changes. A new `PagedUsersResponse` DTO maps `Page<User>` into the response shape required by the ticket. `size` is validated at the controller boundary; anything above the cap returns 400 via Spring's standard validation error handling. The existing `GET /users/{id}` endpoint is untouched.

## Relevant Files

> Paths are relative to `challenges/01-java-feature/` (the challenge's self-contained Maven module).

### Existing Files to Modify

- `src/main/java/com/andercore/usermanagement/controller/UserController.java` — replace existing `getUsers()` (returns `List<User>`) with `getUsers(@RequestParam int page, @RequestParam int size)` returning `PagedUsersResponse`; add `@Validated` to class and `@Min(0)` / `@Min(1) @Max(100)` to the params.
- `src/main/java/com/andercore/usermanagement/service/UserService.java` — add `findAllPaginated(Pageable pageable)` returning `Page<User>`; delegate to `userRepository.findAll(pageable)`. Keep existing `findById(Long)` unchanged.
- `src/test/java/com/andercore/usermanagement/controller/UserControllerTest.java` — add `@WebMvcTest` cases for the new endpoint (happy path, defaults, size > 100, empty page, last page) and a regression for `GET /users/{id}`.
- `src/test/java/com/andercore/usermanagement/service/UserServiceTest.java` — add unit tests for `findAllPaginated` covering Pageable propagation and empty-result behaviour.

### New Files to Create

- `src/main/java/com/andercore/usermanagement/dto/PagedUsersResponse.java` — Java record with `List<User> content`, `long totalElements`, `int totalPages`, `int currentPage`; static factory `from(Page<User> page)` that maps Spring's `Page` (uses `getNumber()` for current page) into the response.
- `src/main/java/com/andercore/usermanagement/web/ValidationExceptionHandler.java` — `@RestControllerAdvice` that maps `ConstraintViolationException` and `MethodArgumentNotValidException` to a 400 response body `{ "error": "<message>" }`. Only create if the starter does not already have one — check before adding.

## Implementation Plan

### Phase 1: Foundation

- Add `PagedUsersResponse` record + `from(Page<User>)` factory. Standalone, no callers yet — safe to commit in isolation.
- Add `ValidationExceptionHandler` if absent. Independent of the new endpoint; ensures any `@Validated` boundary returns a clean 400.

### Phase 2: Core Implementation

- Add `UserService.findAllPaginated(Pageable)` delegating to the existing `UserRepository.findAll(Pageable)`.
- Replace `UserController.getUsers()` with the paginated variant. Build `Pageable` via `PageRequest.of(page, size)`. Wrap the result with `PagedUsersResponse.from(...)`.

### Phase 3: Integration

- Annotate the controller class with `@Validated`; annotate the new params with `@Min(0)` (page) and `@Min(1) @Max(100)` (size). Confirm defaults: `@RequestParam(defaultValue = "0") int page`, `@RequestParam(defaultValue = "20") int size`.
- Verify `GET /users/{id}` continues to resolve (path-variable route must not collide with the new `/users` query-param route — Spring routes by HTTP path, not query string, so this is fine, but confirm by test).
- Wire the exception handler so `size > 100` produces the documented 400 body shape.

## Step by Step Tasks

IMPORTANT: Execute every step in order, top to bottom.

### Step 1: Add `PagedUsersResponse` DTO

- Create `src/main/java/com/andercore/usermanagement/dto/PagedUsersResponse.java` as a `record(List<User> content, long totalElements, int totalPages, int currentPage)` with a `public static PagedUsersResponse from(Page<User> page)` factory using `page.getContent()`, `page.getTotalElements()`, `page.getTotalPages()`, `page.getNumber()`.
- **Done when:** `./mvnw compile` succeeds and no other class references the new type yet.

### Step 2: Add `findAllPaginated` on `UserService`

- Add `public Page<User> findAllPaginated(Pageable pageable)` returning `userRepository.findAll(pageable)`.
- **Done when:** `./mvnw compile` succeeds; the method is callable from a test but not yet wired into the controller.

### Step 3: Replace `UserController.getUsers()` with paginated handler

- Replace the existing `GET /users` mapping with `getUsers(@RequestParam(defaultValue = "0") @Min(0) int page, @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size)` returning `PagedUsersResponse`.
- Inside the method: `var pageable = PageRequest.of(page, size); return PagedUsersResponse.from(userService.findAllPaginated(pageable));`.
- Add `@Validated` on the controller class.
- **Done when:** `./mvnw compile` succeeds; the controller exposes one `GET /users` method with the new signature.

### Step 4: Add or verify `ValidationExceptionHandler`

- If `src/main/java/com/andercore/usermanagement/web/ValidationExceptionHandler.java` does not exist, create a `@RestControllerAdvice` mapping `ConstraintViolationException` → `ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()))`.
- **Done when:** A request with `size=101` returns HTTP 400 with `{ "error": "..." }`.

### Step 5: Write `UserServiceTest.findAllPaginated`

- Add unit tests in `UserServiceTest`: (a) propagates the supplied `Pageable` to `userRepository.findAll`; (b) returns the repository's `Page` unchanged; (c) returns empty page when repository returns empty `Page`. Mock `UserRepository` with Mockito.
- **Done when:** `./mvnw test -Dtest=UserServiceTest` passes.

### Step 6: Write `UserControllerTest` cases

- In `UserControllerTest` (`@WebMvcTest(UserController.class)`):
  - Happy path: `GET /users?page=0&size=2` returns 200 and a body whose `content` length, `totalElements`, `totalPages`, `currentPage` match the mocked `Page`.
  - Defaults: `GET /users` returns 200 with `currentPage=0`; service is called with `PageRequest.of(0, 20)`.
  - Cap exceeded: `GET /users?size=101` returns 400 and `error` field is present.
  - Empty page: mocked empty `Page` → 200 with `content=[]`, `totalElements=0`, `totalPages=0`, `currentPage=0`.
  - Last page: mocked `Page` of 3 elements out of total 23 with size 10, page 2 → `currentPage=2`, `content.length=3`, `totalPages=3`.
  - Regression: `GET /users/{id}` still returns 200 for an existing id and 404 for a missing one (whatever the starter already specifies — match existing behaviour).
- **Done when:** `./mvnw test -Dtest=UserControllerTest` passes.

### Step 7: Run Validation Commands

- Execute every command in Validation Commands.
- **Done when:** all commands exit 0.

## Testing Strategy

### Unit Tests

- `UserServiceTest`:
  - `findAllPaginated_passesPageableToRepository` — verifies the `Pageable` argument is forwarded verbatim.
  - `findAllPaginated_returnsRepositoryPage` — repository returns `Page<User>` of 2 items → service returns same.
  - `findAllPaginated_emptyRepositoryResult` — repository returns `Page.empty(pageable)` → service returns empty page.

### Integration Tests

- `UserControllerTest` (`@WebMvcTest`, MockMvc):
  - Happy path + defaults (see Step 6).
  - Failure path: `size=101` → 400 with `error` field.
  - Existing route regression for `GET /users/{id}`.

### Edge Cases

- `size=0` → 400 (violates `@Min(1)`).
- `page=-1` → 400 (violates `@Min(0)`).
- `size=100` exactly → 200 (boundary, must pass).
- Empty users table → 200 with `content=[]`, `totalElements=0`, `totalPages=0`.
- Last page with partial fill → `currentPage` and `content.length` correctly reflect the partial slice.
- Non-integer query param (`size=abc`) → Spring's default type-mismatch handling returns 400; no explicit work required, but assert in a test.

## Acceptance Criteria

- [ ] `GET /users` accepts optional `page` (default 0) and `size` (default 20, max 100).
- [ ] Response shape is `{ content: User[], totalElements: number, totalPages: number, currentPage: number }`.
- [ ] `GET /users?size=101` returns HTTP 400.
- [ ] Unit tests cover pagination logic and edge cases (empty page, last page).
- [ ] `GET /users/{id}` continues to work; existing tests for it pass unchanged.
- [ ] All existing tests pass with zero regressions.
- [ ] No new linting or compile warnings introduced by this change.

## Validation Commands

- `./mvnw test` — full test suite for the challenge module.
- `./mvnw -Dtest=UserControllerTest,UserServiceTest test` — targeted tests for the change.
- `./mvnw verify` — build + tests + any configured static checks.

## Notes

- Spring Data's `PageRequest.of(page, size)` is 0-indexed, which matches the ticket's `page` default of 0 — no off-by-one translation needed.
- `Page.getNumber()` (current page) is also 0-indexed; map it directly to `currentPage` in the response.
- The ticket does not request a `sort` parameter. Don't add one in this change; if needed later, extend the endpoint with `@RequestParam(required = false) String sort` and translate to `Sort.by(...)`.
- Returning the JPA entity directly (`List<User>` inside the response) preserves whatever serialization the starter already does. If the starter has a `UserDto` projection, mirror that pattern instead — check the existing `GET /users/{id}` handler for the convention.
- `@Validated` on the controller plus `@Min`/`@Max` on params throws `ConstraintViolationException` (vs. `@Valid` on a body which throws `MethodArgumentNotValidException`). The exception handler must cover the constraint-violation case to honour the 400 acceptance criterion.
- Maven wrapper (`./mvnw`) assumed per repo README. Adjust commands if the challenge ships with Gradle instead.
