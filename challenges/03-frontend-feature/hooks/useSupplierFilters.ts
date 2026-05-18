'use client'

import { useRouter, useSearchParams } from 'next/navigation'
import { useCallback } from 'react'
import type { FilterState, SortDirection, SortKey, SupplierStatus } from '@/app/dashboard/suppliers/types'

const DEFAULT_NAME = ''
const DEFAULT_STATUS: SupplierStatus = 'All'
const DEFAULT_SORT_KEY: SortKey = 'name'
const DEFAULT_SORT_DIR: SortDirection = 'asc'

export type UseSupplierFiltersResult = FilterState & {
  setName: (name: string) => void
  setStatus: (status: SupplierStatus) => void
  setSort: (key: SortKey) => void
}

export const useSupplierFilters = (): UseSupplierFiltersResult => {
  const searchParams = useSearchParams()
  const router = useRouter()

  const name = searchParams.get('name') ?? DEFAULT_NAME
  const status = (searchParams.get('status') as SupplierStatus | null) ?? DEFAULT_STATUS
  const sortKey = (searchParams.get('sortKey') as SortKey | null) ?? DEFAULT_SORT_KEY
  const sortDir = (searchParams.get('sortDir') as SortDirection | null) ?? DEFAULT_SORT_DIR

  const push = useCallback(
    (updates: Partial<FilterState>) => {
      const next: FilterState = { name, status, sortKey, sortDir, ...updates }
      const params = new URLSearchParams({
        ...(next.name ? { name: next.name } : {}),
        ...(next.status !== DEFAULT_STATUS ? { status: next.status } : {}),
        sortKey: next.sortKey,
        sortDir: next.sortDir,
      })
      router.replace(`?${params.toString()}`)
    },
    [name, status, sortKey, sortDir, router],
  )

  const setName = useCallback((value: string) => push({ name: value }), [push])
  const setStatus = useCallback((value: SupplierStatus) => push({ status: value }), [push])
  const setSort = useCallback(
    (key: SortKey) =>
      push({
        sortKey: key,
        sortDir: sortKey === key && sortDir === 'asc' ? 'desc' : 'asc',
      }),
    [push, sortKey, sortDir],
  )

  return { name, status, sortKey, sortDir, setName, setStatus, setSort }
}
