# Spec: CKT-5 — Fix Stale Validation Errors in ContactForm

## Summary

The contact form accumulates validation errors across submissions instead of replacing them. After a user corrects a field, the old error for that field persists on the next submit. The fix is a one-line change but requires understanding React's functional state update pattern.

## Root Cause Analysis

**File:** `ContactForm.tsx` — `handleSubmit`  
**Line:** `setErrors((prev) => ({ ...prev, ...newErrors }));`

On each submission, `validate()` returns only the *current* errors. But the spread `{ ...prev, ...newErrors }` merges them into the previous error state. If `newErrors` does not contain a key (because the user fixed that field), the old error from `prev` survives.

**Why it's subtle:** The bug only manifests on the *second* submission after a field that previously had an error is corrected. On the first submission `prev` is empty, so the spread is harmless.

## Fix

Replace:
```typescript
setErrors((prev) => ({ ...prev, ...newErrors }));
```

With:
```typescript
setErrors(newErrors);
```

`newErrors` already contains exactly the current validation state. There is nothing to preserve from the previous render.

## Test Plan

| Test | What it verifies |
|------|-----------------|
| First empty submit shows all 3 errors | Validation works |
| Correct email → second submit removes email error | **Regression test for CKT-5** |
| Three consecutive submits don't duplicate error messages | Accumulation is prevented |
| Valid form shows success message | Happy path |

## Acceptance Checklist

- [ ] Correcting a field and resubmitting removes that field's error
- [ ] Errors from other uncorrected fields still display correctly
- [ ] Regression test is passing
- [ ] No stale errors remain from previous submissions
