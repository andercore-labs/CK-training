# Solution Guide: CKT-5 — Fix Stale Validation Errors

## The Fix

In `ContactForm.tsx`, `handleSubmit`:

```diff
- setErrors((prev) => ({ ...prev, ...newErrors }));
+ setErrors(newErrors);
```

That's it. One character removed (`(prev) => ({ ...prev, ...`) — the rest is unchanged.

## Why This Works

`validate()` always returns a complete, self-contained set of current errors. There is no reason to merge it with the previous state — previous errors are either still present in `newErrors` (if the field is still invalid) or correctly absent (if the user fixed it). The functional update form `(prev) => ...` is only needed when the new state depends on the previous state in a way that can't be captured synchronously — this case doesn't qualify.

## Kitchen Skills Invoked

```
1. /plan:planning-recipe                         → Generated spec.md with root cause analysis
2. /typescript-services:production-code-recipe   → Identified the bug and wrote the fix
3. /typescript-services:test-code-recipe         → Wrote 4 RTL tests including the regression
4. /workflows:github-recipe                      → Branch, commit, PR
```

## Common Mistakes

- Adding `Object.keys(prev).filter(k => !Object.keys(newErrors).includes(k))` to manually delete stale keys — over-engineered; just replace the whole object
- Thinking you need `useEffect` or `useRef` to solve this — state replacement is sufficient
- Not writing the regression test first (TDD approach would have caught this pattern)
