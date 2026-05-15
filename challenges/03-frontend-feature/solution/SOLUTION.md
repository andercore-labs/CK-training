# Solution Guide: CKT-4 — Filterable & Sortable Supplier Table

## What Changed

| File | Change |
|------|--------|
| `SupplierTable.tsx` | Added search input, status dropdown, sortable headers, URL param sync, `useMemo` filtering |

## Key Design Decisions

- **URL as state** — `useSearchParams` + `useRouter().replace()` rather than `useState`. Filter state survives refresh and can be bookmarked. This is the Next.js 14 App Router pattern.
- **`useMemo` for derived data** — filtering and sorting are pure transformations of `suppliers` + the URL params. No side effects.
- **Debounce local only** — the text input is `useState` for immediate feedback; the URL update is debounced. The URL and displayed rows stay in sync via the debounced value.
- **`aria-sort`** — accessibility requirement for sortable table columns (WCAG 1.3.1).

## Kitchen Skills Invoked

```
1. /plan:planning-recipe                          → Generated spec.md with state design
2. /typescript-services:production-code-recipe    → Wrote SupplierTable.tsx with URL params + useMemo
3. /typescript-services:test-code-recipe          → Wrote SupplierTable.test.tsx with RTL
4. /workflows:github-recipe                       → Branch, commit, PR
```

## Common Mistakes

- Using `useState` for filter/sort instead of URL params — state is lost on refresh
- Not wrapping the sort comparator result in `[...result].sort()` — `Array.sort()` mutates in place; always copy first
- Forgetting `aria-sort` on `<th>` — the test-code-recipe will catch this
- Debouncing the URL update but not the displayed rows — users see the table change before the URL does if done incorrectly
