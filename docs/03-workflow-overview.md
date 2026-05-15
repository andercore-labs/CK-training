# 03 — Workflow: Jira → Spec → Code → PR

## The Full Loop

```
Jira ticket
    ↓
/plan:planning-recipe  →  spec.md
    ↓
/[lang]:production-code-recipe  →  implementation files
    ↓
/[lang]:test-code-recipe  →  test files
    ↓
/workflows:github-recipe  →  branch + commit + PR
    ↓
PR review + merge
```

Every challenge in this repo follows this exact loop.

---

## Step 1: Read the Jira Ticket

Before invoking any skill, read the ticket. Kitchen skills are powerful but they work on what you give them. A shallow prompt produces shallow output.

What to extract from the ticket:
- **What** needs to change (the specific behaviour)
- **Why** it's needed (context for design decisions)
- **Acceptance criteria** (these map directly to test cases)
- **Tech notes** (stack constraints, things to preserve)

---

## Step 2: Generate the Spec

```
/plan:planning-recipe
```

**What to say:**  
_"Generate a spec for [ticket key]: [ticket summary]"_

Optionally paste the full AC from Jira into the prompt.

**What comes out:**
- Summary of current state vs. target state
- Numbered implementation tasks with specific file, class, method names
- API contract (request/response schema for features)
- Root cause analysis (for bugs)
- Test plan with named test cases
- Acceptance checklist matching Jira ACs

**Save the spec.** Reference it in every subsequent skill invocation.

---

## Step 3: Implement

### Feature story
```
/java-services:production-code-recipe
```
or
```
/typescript-services:production-code-recipe
```

**What to say:**  
_"Implement the spec in spec.md. Key files: [list them]"_

The recipe knows your patterns. You supply the what; it supplies the how.

### Bug ticket
Same skill invocation. For bugs, emphasise the root cause and fix boundary:

_"Fix the NPE as described in spec.md. Change only OrderService.java and OrderController.java."_

**Review the output** before accepting. Kitchen output is a strong starting point — not a final answer.

---

## Step 4: Write Tests

```
/java-services:test-code-recipe
```
or
```
/typescript-services:test-code-recipe
```

**What to say:**  
_"Write tests for [the feature/fix] as described in spec.md test plan"_

For bugs: always write the regression test first. The test should fail against the buggy code and pass after the fix.

Run tests before proceeding:
```bash
./mvnw test          # Java
npm test             # TypeScript
```

All tests must pass.

---

## Step 5: Create the PR

```
/workflows:github-recipe
```

**What to say:**  
_"Create a branch for [ticket key] and open a PR"_

The recipe will:
1. Create a branch named after the ticket (e.g., `feature/CKT-2-paginated-users`)
2. Stage and commit changed files with a conventional commit message
3. Push to remote
4. Open a PR with the Jira ticket key in the title and a structured description

**Review the PR description** before confirming. Add context the recipe couldn't infer.

---

## Feature Story vs. Bug Ticket: Key Differences

| Aspect | Feature story | Bug ticket |
|--------|--------------|------------|
| Spec section | Implementation plan | Root cause analysis |
| Test priority | Happy path + edge cases | Regression test first |
| Code change scope | New methods/endpoints | Targeted fix, minimal change |
| PR description | What was added | What was broken and how it was fixed |

---

## Common Mistakes

**Skipping the spec.** Jumping straight from Jira to code produces code that's hard to review. The spec is the shared language between you, Claude, and your reviewer.

**Accepting Kitchen output without reading it.** Skills produce good code, not perfect code. Read every line before committing.

**Writing all tests after all code.** Write tests as you go. For bugs: write the regression test before the fix and watch it fail.

**Vague prompts.** "Fix the bug" gives Kitchen nothing to work with. "Fix the NPE in `OrderService.processOrder()` at line 20 as described in spec.md" gives it everything.

---

## Quick Reference Card

```
1. Read Jira ticket              → understand ACs and constraints
2. /plan:planning-recipe         → spec.md with implementation plan
3. /[lang]:production-code-recipe → implementation
4. /[lang]:test-code-recipe       → tests (run them)
5. /workflows:github-recipe       → branch + commit + PR
```

---

## Next Step

Pick a challenge and work through it:

- [Challenge 01 — Java Feature (CKT-2)](../challenges/01-java-feature/CHALLENGE.md)
- [Challenge 02 — Java Bug (CKT-3)](../challenges/02-java-bug/CHALLENGE.md)
- [Challenge 03 — Frontend Feature (CKT-4)](../challenges/03-frontend-feature/CHALLENGE.md)
- [Challenge 04 — Frontend Bug (CKT-5)](../challenges/04-frontend-bug/CHALLENGE.md)
