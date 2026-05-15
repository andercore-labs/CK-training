# Spec: [TICKET-KEY] — [Ticket Summary]

## Summary

<!-- 1-2 sentences: what this ticket does and why it matters -->

## Current State

<!-- What exists now that needs to change. Reference specific files and methods. -->

## Target State

<!-- What the system will look like after this change. Be concrete. -->

## Implementation Plan

<!-- Numbered list of tasks. Include: file path, class name, method name, what it does. -->

1. **`path/to/File.java`** — Add `methodName(params)`:
   - What it does
   - Key constraint or invariant

2. **`path/to/OtherFile.java`** — Modify `existingMethod()`:
   - What changes and why

<!-- For bugs, replace the plan with: -->
<!-- ## Root Cause Analysis -->
<!-- File + line + why the exception/bug happens -->
<!-- ## Fix Strategy -->
<!-- Minimal change that solves it + why this approach -->

## API Contract (features only)

**Request:**
```
METHOD /path?param=value
```

**Response 200:**
```json
{ "field": "value" }
```

**Response 4xx:**
```json
{ "error": "descriptive message" }
```

## Test Plan

| Test case | Type | What it verifies |
|-----------|------|-----------------|
| Happy path | Unit | Core behaviour works |
| Edge case 1 | Unit | Boundary condition |
| Regression (bugs only) | Unit | Bug cannot reoccur |

## Acceptance Checklist

<!-- Copy ACs from Jira and convert to checkboxes -->
- [ ] AC 1
- [ ] AC 2
- [ ] Tests passing
- [ ] PR opened
