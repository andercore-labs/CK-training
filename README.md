# Claude's Kitchen Training

Engineering onboarding for Claude's Kitchen — the skill layer that makes Claude aware of your team's patterns, conventions, and workflows.

**Jira project:** [CKT — Claudes Kitchen Training](https://impetusde.atlassian.net/browse/CKT)

---

## What You Will Learn

By completing this training you will be able to:

1. Install and configure Claude Code + Kitchen skills
2. Explain the difference between Kitchen and standalone Claude
3. Convert a Jira ticket into a spec file using `/plan:planning-recipe`
4. Implement a feature or fix a bug using the correct production-code-recipe
5. Write tests using the correct test-code-recipe
6. Open a PR using `/workflows:github-recipe`

---

## Prerequisites

- Claude Code CLI installed and authenticated
- Java 21 and Maven (for challenges 01–02)
- Node.js 20 and npm (for challenges 03–04)
- Access to the `CKT` Jira project at https://impetusde.atlassian.net/browse/CKT
- Kitchen skills installed (see [Installation](docs/01-installation.md))

---

## Getting Started

### Create Your Personal Branch

Every team member works on their own branch. Before touching any code, create a branch with your name in it:

```bash
git checkout -b training/CKT-0-<your_name>
# examples:
# training/CKT-0-alice
# training/CKT-0-bob
```

Push it immediately so your progress is visible:

```bash
git push -u origin training/CKT-0-<your_name>
```

All your work — specs, code changes, test additions — goes on this branch. Do not work directly on `main`.

---

Work through the docs in order, then pick any challenge.

### Documentation

| | Guide | What it covers |
|-|-------|---------------|
| 1 | [Installation](docs/01-installation.md) | Claude Code CLI, Kitchen plugin, Jira config |
| 2 | [Kitchen vs Standalone](docs/02-kitchen-vs-standalone.md) | What skills add, when to invoke them |
| 3 | [Workflow Overview](docs/03-workflow-overview.md) | Jira → spec → code → tests → PR |

---

## Challenges

Each challenge is a self-contained codebase with a real Jira ticket, starter code, and a reference solution. Work through the steps in `CHALLENGE.md` independently before checking the solution.

### Java Backend

| # | Ticket | Type | Points | Skills |
|---|--------|------|--------|--------|
| 01 | [CKT-2: Paginated user endpoint](challenges/01-java-feature/CHALLENGE.md) | Feature | 5 | `plan` → `java:production` → `java:test` → `github` |
| 02 | [CKT-3: NPE in OrderService](challenges/02-java-bug/CHALLENGE.md) | Bug | 3 | `plan` → `java:production` → `java:test` → `github` |

### Frontend (Next.js 14 / TypeScript)

| # | Ticket | Type | Points | Skills |
|---|--------|------|--------|--------|
| 03 | [CKT-4: Filterable supplier table](challenges/03-frontend-feature/CHALLENGE.md) | Feature | 5 | `plan` → `ts:production` → `ts:test` → `github` |
| 04 | [CKT-5: Stale form validation](challenges/04-frontend-bug/CHALLENGE.md) | Bug | 3 | `plan` → `ts:production` → `ts:test` → `github` |

---

## The Kitchen Workflow (Quick Reference)

```
1. Read the Jira ticket → understand ACs and constraints
                            ↓
2. /plan:planning-recipe → spec.md (your implementation contract)
                            ↓
3. /java-services:production-code-recipe    (Java)
   /typescript-services:production-code-recipe  (TS/Next.js)
                            ↓
4. /java-services:test-code-recipe          (Java)
   /typescript-services:test-code-recipe    (TS/Next.js)
   → Run tests. All pass before moving on.
                            ↓
5. /workflows:github-recipe → branch + commit + PR
```

---

## Skill Cheat Sheet

| Skill | When to invoke |
|-------|---------------|
| `/plan:planning-recipe` | Any ticket — feature or bug — before writing code |
| `/java-services:production-code-recipe` | Writing or modifying Java src/ files |
| `/java-services:test-code-recipe` | Writing Java test files |
| `/typescript-services:production-code-recipe` | Writing or modifying TypeScript src/ files |
| `/typescript-services:test-code-recipe` | Writing TypeScript test files |
| `/workflows:github-recipe` | Creating branches, commits, PRs |
| `/workflows:jira-recipe` | Updating Jira ticket status, adding comments |

---

## Key Concepts

### Kitchen vs Standalone

Kitchen skills embed your team's patterns into Claude's context. Without them, Claude writes valid but generic code that may not match your conventions. See [02 — Kitchen vs Standalone](docs/02-kitchen-vs-standalone.md).

### The Spec File

The spec is the bridge between the Jira ticket and the code. It names the files, methods, and tests before you write them. It is also the primary artefact for code review — reviewers read the spec first. See `templates/spec-template.md`.

### Feature vs Bug Workflow

The workflow is the same, but the spec sections differ:
- **Feature:** implementation plan + API contract + test plan
- **Bug:** root cause analysis + fix strategy + regression test first

---

## Repo Structure

```
CK-training/
├── README.md                        ← you are here
├── docs/
│   ├── 01-installation.md
│   ├── 02-kitchen-vs-standalone.md
│   └── 03-workflow-overview.md
├── templates/
│   ├── spec-template.md             ← blank spec to fill in
│   └── pr-description-template.md  ← PR description starter
└── challenges/
    ├── 01-java-feature/             ← CKT-2, Spring Boot
    │   ├── CHALLENGE.md             ← instructions, step-by-step
    │   ├── pom.xml
    │   ├── src/                     ← starter code (incomplete)
    │   └── solution/                ← reference solution
    ├── 02-java-bug/                 ← CKT-3, Spring Boot
    ├── 03-frontend-feature/         ← CKT-4, Next.js 14
    └── 04-frontend-bug/             ← CKT-5, Next.js 14
```

---

## Completing a Challenge

For each challenge, your deliverables are:

1. `my-spec.md` — your spec file (compare with `solution/spec.md`)
2. Modified starter code — implementation and tests passing
3. A PR opened against `main` via `/workflows:github-recipe`

You are done when:
- `./mvnw test` or `npm test` passes with no failures
- The PR is open and links to the Jira ticket

---

## Getting Help

If you are stuck:
- Re-read the CHALLENGE.md step you are on
- Check `solution/SOLUTION.md` for the approach (not the code)
- Ask in `#claude-kitchen` on Slack
- Open the Jira ticket for the original context

Do not look at `solution/src/` until you have made a genuine attempt. The value is in the process, not the output.
