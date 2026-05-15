# Challenge 04 — Frontend Bug: Stale Form Validation Errors

**Jira:** [CKT-5](https://impetusde.atlassian.net/browse/CKT-5)  
**Type:** Bug  
**Priority:** Medium  
**Estimated effort:** 3 story points  
**Stack:** Next.js 14 App Router, TypeScript (strict), React Testing Library

---

## Your Task

The contact form in the onboarding flow accumulates validation errors across submissions. When a user corrects a field and resubmits, the old error for the corrected field persists alongside new errors. Find the bug, fix it, and add a regression test.

---

## Setup

```bash
cd challenges/04-frontend-bug
npm install
npm run dev     # http://localhost:3000/onboarding
npm test
```

---

## Reproduce the Bug

1. Open `http://localhost:3000/onboarding`
2. Click **Submit** with all fields empty — three errors appear (expected)
3. Type a valid email in the Email field
4. Click **Submit** again
5. **Bug:** The email error still shows, even though the email is now valid

---

## Step-by-Step

### Step 1 — Read the Jira ticket

Open [CKT-5](https://impetusde.atlassian.net/browse/CKT-5). The ticket includes a root cause hint — use it.

### Step 2 — Reproduce manually

Run `npm run dev` and follow the reproduction steps above. Observe the stale error with your own eyes before reading the code.

### Step 3 — Locate the bug

Open `components/ContactForm.tsx` and find the `handleSubmit` function. Read it carefully. The bug is in a single line.

> Hint: Look at how `setErrors` is called. What happens to a key in `prev` that is NOT in `newErrors`?

### Step 4 — Generate a spec

```
/plan:planning-recipe
```

Tell it: _"Generate a bug fix spec for CKT-5: stale validation errors in ContactForm"_

The spec must include: root cause analysis, the exact fix, and a test plan with the regression test described precisely.

**Compare with:** `solution/spec.md`

### Step 5 — Fix the bug

```
/typescript-services:production-code-recipe
```

Tell it: _"Fix the stale error bug described in my-spec.md in ContactForm.tsx"_

The fix is one line. Do not over-engineer it.

### Step 6 — Write the regression test

```
/typescript-services:test-code-recipe
```

Tell it: _"Write a regression test for CKT-5 — correcting the email field removes its error on resubmit"_

This is the most important test: it must fail against the buggy code and pass after the fix.

### Step 7 — Verify

```bash
npm test
```

### Step 8 — PR

```
/workflows:github-recipe
```

---

## Acceptance Criteria (from CKT-5)

- [ ] Correcting a field and resubmitting removes that field's error
- [ ] Errors for still-invalid fields remain visible
- [ ] Regression test is passing
- [ ] No duplicate error messages after multiple submissions

---

## Files

| File | Purpose |
|------|---------|
| `components/ContactForm.tsx` | Buggy component — find the one-line bug |
| `app/onboarding/page.tsx` | Page rendering `<ContactForm />` |
| `solution/components/ContactForm.tsx` | Fixed version |
| `solution/components/ContactForm.test.tsx` | Reference tests |
| `solution/spec.md` | Root cause analysis + fix strategy |
| `solution/SOLUTION.md` | One-line explanation of the fix |
