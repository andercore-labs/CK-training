# Spec: CKT-4 — Filterable & Sortable Supplier Table

## Summary

Add client-side filtering and sorting to `SupplierTable`. The component currently renders all suppliers as a static list. This spec describes the state design, URL persistence strategy, debounce approach, and test plan.

## Current State

- `SupplierTable` renders all suppliers from `useSuppliers()` with no controls
- No search, no filter dropdown, no sort capability
- No URL state

## Target State

- Text search input filters suppliers by name (debounced 300ms)
- Status dropdown: All | Active | Inactive | Pending
- Column headers are clickable, toggling sort asc/desc
- Filter and sort state lives in URL query params (`?search=acme&status=Active&sort=name&dir=asc`)
- "No suppliers found" shown when results are empty

## State Design

All state is derived from `useSearchParams()` — no local `useState` for filter/sort (except the raw search input for controlled input UX). This makes the URL the single source of truth and enables bookmarking/sharing.

| URL param | Type | Default |
|-----------|------|---------|
| `search`  | string | `''` |
| `status`  | `'All' \| SupplierStatus` | `'All'` |
| `sort`    | `keyof Supplier` | `'name'` |
| `dir`     | `'asc' \| 'desc'` | `'asc'` |

## Implementation Plan

1. Create `useDebounce<T>(value, delay)` utility inside the component file
2. Read params from `useSearchParams()`, write via `useRouter().replace()`
3. `searchInput` is local `useState` for the controlled input; URL update debounced via `useEffect`
4. `displayedSuppliers` computed with `useMemo` — filter then sort
5. Render search input and status `<select>` above the table
6. `<th>` elements get `onClick` → `handleSort(column)` and `aria-sort` attribute
7. Show "No suppliers found" `<td colSpan={4}>` when `displayedSuppliers.length === 0`

## Test Plan

| Test | Assertion |
|------|-----------|
| Renders all suppliers by default | 3 rows visible |
| Search input filters by name | Only matching row visible after debounce |
| Empty search shows "No suppliers found" | Message in DOM |
| Status dropdown calls `router.replace` with `status=Active` | URL update verified |
| Column header click passes `sort=country` to router | URL update verified |

## Acceptance Checklist

- [ ] Text search debounced 300ms, filters by supplier name
- [ ] Status dropdown: All / Active / Inactive / Pending
- [ ] Column headers sortable, toggles asc/desc
- [ ] Filter + sort state in URL query params
- [ ] "No suppliers found" when empty
- [ ] React Testing Library tests passing
