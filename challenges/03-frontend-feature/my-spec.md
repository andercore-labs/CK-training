# Spec: CKT-4 — Add filterable and sortable data table to the supplier dashboard

## Summary

The supplier dashboard renders a static list. This feature adds client-side filtering by name (debounced text search) and status (dropdown), column sorting, and URL query param persistence so ops team members can find suppliers quickly and share filtered views.

## User Story

As an ops team member, I want to filter and sort the supplier list by name, status, and column headers so that I can quickly locate the suppliers I need without scrolling a static list.

## Problem

`app/dashboard/suppliers/page.tsx` renders the result of `useSuppliers()` as a plain list. There is no search, no status filter, no sorting, and no way to share a filtered view via URL.

## Solution

Add three new units alongside the existing page:

1. **`useSupplierFilters` hook** — reads `name`, `status`, `sortKey`, `sortDir` from URL search params and returns typed state + update functions.
2. **`SupplierFilters` component** — text input (300 ms debounced) + status `<select>`; writes changes to URL params.
3. **`SupplierTable` component** — renders the 4-column table; applies filter/sort derived from URL params; `<th>` click toggles sort direction.

The page composes these three units. Filter/sort is entirely client-side using the full list from `useSuppliers()`.

## Relevant Files

### Modified
| File | Change |
|------|--------|
| `app/dashboard/suppliers/page.tsx` | Wrap client subtree in `<Suspense>`; render `SupplierFilters` + `SupplierTable` |

### New
| File | Purpose |
|------|---------|
| `app/dashboard/suppliers/types.ts` | `Supplier`, `SortKey`, `SortDirection`, `SupplierStatus` |
| `hooks/useSupplierFilters.ts` | URL param state — read via `useSearchParams`, write via `useRouter.replace` |
| `app/dashboard/suppliers/_components/SupplierFilters.tsx` | Search input + status dropdown |
| `app/dashboard/suppliers/_components/SupplierTable.tsx` | Sortable, filterable table |
| `app/dashboard/suppliers/__tests__/SupplierTable.test.tsx` | RTL tests |

## Implementation Plan

### Phase 1 — Types

1. **`app/dashboard/suppliers/types.ts`** — Define shared types:
   - `SupplierStatus`: `'All' | 'Active' | 'Inactive' | 'Pending'`
   - `SortKey`: `'name' | 'status' | 'country' | 'createdAt'`
   - `SortDirection`: `'asc' | 'desc'`
   - `Supplier`: `{ id: string; name: string; status: Exclude<SupplierStatus, 'All'>; country: string; createdAt: string }`

### Phase 2 — Hook & Components

2. **`hooks/useSupplierFilters.ts`** — Client hook (`'use client'`):
   - Read `name`, `status`, `sortKey`, `sortDir` from `useSearchParams()`
   - Return typed `FilterState` + `setName`, `setStatus`, `setSort` functions
   - Each setter calls `router.replace` with updated params (preserves other params)
   - Default: `status = 'All'`, `sortKey = 'name'`, `sortDir = 'asc'`

3. **`app/dashboard/suppliers/_components/SupplierFilters.tsx`** — Client component:
   - Text `<input>` bound to local state; `useEffect` debounces 300 ms before calling `setName`
   - `<select>` with options `All | Active | Inactive | Pending`; `onChange` calls `setStatus`
   - Styled with TailwindCSS

4. **`app/dashboard/suppliers/_components/SupplierTable.tsx`** — Client component:
   - Accepts `suppliers: Supplier[]` prop; reads filter/sort from `useSupplierFilters()`
   - Derives `displayedSuppliers`: filter by `name` (case-insensitive `includes`), filter by `status` (skip when `'All'`), then sort by `sortKey`/`sortDir`
   - Renders `<table>` with columns: name, status, country, createdAt
   - Each `<th>` has an `onClick` that calls `setSort`; active sort column shows `↑` / `↓` indicator

5. **`app/dashboard/suppliers/page.tsx`** — Server component update:
   - Import `SupplierFilters`, `SupplierTable`, `useSuppliers`
   - Wrap the client subtree in `<Suspense fallback={<p>Loading…</p>}>` (required for `useSearchParams`)
   - Pass supplier data as prop to `SupplierTable`

### Phase 3 — Tests

6. **`app/dashboard/suppliers/__tests__/SupplierTable.test.tsx`** — RTL tests:
   - Render helper with `next/navigation` mocks for `useSearchParams` and `useRouter`
   - One test per AC (see Test Plan)

## Test Plan

| Test case | Type | What it verifies |
|-----------|------|-----------------|
| All 4 columns rendered | Unit (RTL) | name, status, country, createdAt headers present |
| Name filter hides non-matching rows | Unit (RTL) | Only rows matching search string shown |
| Status filter hides non-matching rows | Unit (RTL) | `status='Active'` param hides Inactive/Pending rows |
| Sort asc sets `↑` indicator and orders rows | Unit (RTL) | First row is alphabetically first |
| Sort desc toggles to `↓` and reverses order | Unit (RTL) | Clicking sorted column flips direction |
| Filter params written to URL | Unit (RTL) | `router.replace` called with correct search string |

## Acceptance Checklist

- [ ] Columns: name, status, country, createdAt visible
- [ ] Text search filters by supplier name (debounced 300 ms)
- [ ] Status dropdown: All \| Active \| Inactive \| Pending
- [ ] Column header click toggles sort asc/desc
- [ ] Filter/sort state persists in URL query params
- [ ] All RTL tests pass
- [ ] `npm run build` succeeds (no type errors)
- [ ] PR opened and linked to CKT-4

## Validation Commands

```bash
npm test -- --testPathPattern=SupplierTable
npm run build
```

## Notes

- Filter/sort is client-side only — `useSuppliers()` always returns the full list.
- `useSearchParams()` is a Client Component hook; the page's `<Suspense>` boundary is mandatory in Next.js 14 App Router.
- Debounce is implemented with `useEffect` + `setTimeout` / `clearTimeout` — no extra library needed.
- No new npm dependencies required.
