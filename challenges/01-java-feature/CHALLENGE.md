# Challenge 01 — Java Feature: Paginated User Endpoint

**Jira:** [CKT-2](https://impetusde.atlassian.net/browse/CKT-2)  
**Type:** Feature Story  
**Estimated effort:** 5 story points  
**Stack:** Java 21, Spring Boot 3, Spring Data JPA

---

## Your Task

The `GET /users` endpoint currently returns all users in a single response. Your job is to replace it with a paginated version that accepts `page` and `size` query parameters and returns metadata alongside the results.

This challenge covers the full Kitchen workflow:

```
Jira ticket → spec file → production code → tests → PR
```

---

## Setup

```bash
cd challenges/01-java-feature
./mvnw spring-boot:run        # starts on :8080
./mvnw test                   # runs existing tests
```

---

## Step-by-Step

### Step 1 — Read the Jira ticket

Open [CKT-2](https://impetusde.atlassian.net/browse/CKT-2) and read the acceptance criteria carefully before writing any code.

### Step 2 — Generate a spec file

Invoke the planning skill to convert the Jira story into an implementation spec:

```
/plan:planning-recipe
```

Tell it: _"Generate a spec for CKT-2: Add paginated GET /users endpoint"_

Review the output. Check that it covers:
- The `PageResult<T>` response shape
- Validation rule (size ≤ 100)
- Which layer owns the validation (service, not controller)
- Test cases

Save the spec as `my-spec.md` in this directory.

**Compare with:** `solution/spec.md`

### Step 3 — Implement the feature

Invoke the Java production code recipe:

```
/java-services:production-code-recipe
```

Tell it: _"Implement the spec in my-spec.md for the user-management service"_

Key files to modify:
- `src/main/java/com/andercore/usermgmt/service/UserService.java` — add `getPage(int, int)`
- `src/main/java/com/andercore/usermgmt/controller/UserController.java` — update `GET /users`

### Step 4 — Write the tests

```
/java-services:test-code-recipe
```

Tell it: _"Write @WebMvcTest tests for the paginated GET /users endpoint"_

Tests to cover (check `UserControllerTest.java` TODOs):
- Default params return paginated response with metadata
- `size=101` returns 400
- Empty page returns empty `content` array

### Step 5 — Verify

```bash
./mvnw test
```

All tests must pass before moving to the PR step.

### Step 6 — Create the PR

```
/workflows:github-recipe
```

Tell it: _"Create a branch and PR for CKT-2"_

---

## Acceptance Criteria (from CKT-2)

- [ ] `GET /users?page=0&size=20` returns `{ content, totalElements, totalPages, currentPage }`
- [ ] `GET /users?size=101` returns 400
- [ ] `GET /users/{id}` still works unchanged
- [ ] Unit tests cover all edge cases
- [ ] PR opened against `main`

---

## Files

| File | Purpose |
|------|---------|
| `src/.../UserController.java` | Starter — `GET /users` returns `List<User>` (replace this) |
| `src/.../UserService.java` | Starter — has `getAllUsers()` (replace with `getPage()`) |
| `src/.../UserControllerTest.java` | Starter — has 2 tests and TODO comments for 3 more |
| `solution/spec.md` | Reference spec |
| `solution/SOLUTION.md` | Explanation of the solution approach |
| `solution/src/` | Full working solution |
