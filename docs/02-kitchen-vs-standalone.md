# 02 — Kitchen vs Claude Standalone

## The Core Difference

**Claude standalone** (claude.ai, API) is a general-purpose assistant. You get good output from clear prompts.

**Claude's Kitchen** adds a skill layer: pre-built, domain-specific prompting recipes that enforce your team's actual patterns — naming conventions, test structure, error handling style, framework idioms — without you having to describe them every time.

---

## What a Skill Does

A skill is a SKILL.md file that loads into Claude's context before you type your request. It contains:

- **Patterns to enforce** (e.g., "use constructor injection, never field injection")
- **Patterns to avoid** (e.g., "never use `Optional.get()` without checking")
- **Examples** in the exact style your team uses
- **Decision trees** for common situations

When you invoke `/java-services:production-code-recipe`, Claude receives all of that context before generating a single line of code. The output conforms to your team's style without you having to specify it.

---

## Side-by-Side Example

### Prompt: "Add a paginated endpoint"

**Standalone Claude:**
```java
// Reasonable but generic — may use field injection, 
// may return Page<T> directly, may skip validation
@GetMapping
public Page<User> getUsers(Pageable pageable) {
    return userRepository.findAll(pageable);
}
```

**With `/java-services:production-code-recipe`:**
```java
// Constructor injection, custom PageResult record,
// size validation, no Spring internals in the response
@GetMapping
public ResponseEntity<?> getUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    try {
        return ResponseEntity.ok(userService.getPage(page, size));
    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
```

The second version matches what your team's code review would approve. The first requires correction.

---

## When to Invoke Which Skill

| Task | Skill to invoke |
|------|----------------|
| Convert Jira story → spec file | `/plan:planning-recipe` |
| Write production Java code | `/java-services:production-code-recipe` |
| Write Java tests | `/java-services:test-code-recipe` |
| Write production TypeScript/Next.js code | `/typescript-services:production-code-recipe` |
| Write TypeScript tests | `/typescript-services:test-code-recipe` |
| Create branch, commit, open PR | `/workflows:github-recipe` |
| Create/update/search Jira tickets | `/workflows:jira-recipe` |

---

## The Critical Rule: Invoke First

From `CLAUDE.md`:

> **Skill match? → Invoke | Multi-step? → Task | Single? → Direct**  
> **Violation: Skip skill = FAIL**

If you have a Java production code task, invoke the recipe *before* asking Claude to write anything. Claude's Kitchen is opt-in per request — if you don't invoke the skill, you get standalone behaviour.

---

## What Kitchen Does NOT Do

- It does not replace reading the Jira ticket — you still need to understand the requirement
- It does not replace code review — the output is a starting point, not a final answer
- It does not make decisions about architecture — you still choose the approach

Think of skills as a senior engineer pair-programming with you who knows your codebase conventions. They need you to explain the task; they supply the pattern knowledge.

**You are in the driver's seat and in full control!**

---

## Skill Chaining

For a full feature workflow, skills chain together:

```
/plan:planning-recipe        → spec.md
/java-services:production-code-recipe  → implementation
/java-services:test-code-recipe        → tests
/workflows:github-recipe               → branch + PR
```

Each skill output feeds the next. The spec becomes the prompt context for the production-code-recipe. The implementation files become the context for the test-code-recipe.

---

## Next Step

→ [03 — Workflow: Jira → Spec → Code → PR](03-workflow-overview.md)
