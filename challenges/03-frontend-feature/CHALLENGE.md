# Challenge 03 — Frontend Feature: Filterable Supplier Table

**Jira:** [CKT-4](https://impetusde.atlassian.net/browse/CKT-4)  
**Type:** Feature Story  
**Estimated effort:** 5 story points  
**Stack:** Next.js 14 App Router, TypeScript (strict), TailwindCSS, React Testing Library

---

## Your Task

The supplier dashboard renders a static list of suppliers. Your job is to add:
- Text search (debounced 300ms) by supplier name
- Status dropdown filter: All | Active | Inactive | Pending
- Sortable column headers
- Filter and sort state persisted in URL query params

---

## Setup

```bash
cd challenges/03-frontend-feature
npm install
npm run dev     # http://localhost:3000/dashboard
npm test        # run existing tests
```

---

## Step-by-Step

### Step 1 — Read the Jira ticket

Open [CKT-4](https://impetusde.atlassian.net/browse/CKT-4). Pay special attention to: debounce requirement (300ms), URL persistence, and the "No suppliers found" empty state.

### Step 2 — Explore the starter

Open `components/SupplierTable.tsx`. It renders all suppliers from `useSuppliers()` with no controls. Read the TODO comment — it lists exactly what to add.

Also look at:
- `types/supplier.ts` — the `Supplier` type
- `hooks/useSuppliers.ts` — provides mock data

### Step 3 — Generate a spec

```
/plan:planning-recipe
```

Tell it: _"Generate a spec for CKT-4: Add filterable supplier table with URL state"_

The spec should address: state design (URL vs useState), debounce strategy, `useMemo` for derived rows, accessibility (`aria-sort`).

**Compare with:** `solution/spec.md`

### Step 4 — Implement

```
/typescript-services:production-code-recipe
```

Tell it: _"Implement the spec for SupplierTable.tsx — filtering, sorting, URL params"_

Key patterns to use:
- `useSearchParams` + `useRouter` from `next/navigation` for URL state
- `useMemo` for the filtered + sorted supplier list
- `useCallback` for stable event handlers

### Step 5 — Write tests

```
/typescript-services:test-code-recipe
```

Tell it: _"Write React Testing Library tests for the filterable SupplierTable"_

Tests to cover:
- All suppliers render by default
- Name search filters rows
- Empty search shows "No suppliers found"
- Status filter updates URL params
- Column sort updates URL params

### Step 6 — Verify

```bash
npm test
npm run build    # must succeed with no TypeScript errors
```

### Step 7 — PR

```
/workflows:github-recipe
```

---

## Acceptance Criteria (from CKT-4)

- [ ] Text search input filters by supplier name, debounced 300ms
- [ ] Status dropdown: All | Active | Inactive | Pending
- [ ] Column headers sortable, toggle asc/desc
- [ ] Filter + sort state in URL query params
- [ ] "No suppliers found" message when no results
- [ ] React Testing Library tests passing

---

## Files

| File | Purpose |
|------|---------|
| `components/SupplierTable.tsx` | Starter — static table, no filtering |
| `hooks/useSuppliers.ts` | Returns 15 mock suppliers |
| `types/supplier.ts` | `Supplier` and `SupplierStatus` types |
| `app/dashboard/page.tsx` | Page that renders `<SupplierTable />` |
| `solution/components/SupplierTable.tsx` | Full solution |
| `solution/components/SupplierTable.test.tsx` | Reference tests |
| `solution/spec.md` | Reference spec |
