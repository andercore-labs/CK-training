'use client'

import { useSupplierFilters } from '@/hooks/useSupplierFilters'
import type { Supplier, SortKey } from '@/app/dashboard/suppliers/types'

const SORT_INDICATOR = { asc: '↑', desc: '↓' } as const

type Column = Readonly<{ key: SortKey; label: string }>

const COLUMNS: readonly Column[] = [
  { key: 'name', label: 'Name' },
  { key: 'status', label: 'Status' },
  { key: 'country', label: 'Country' },
  { key: 'createdAt', label: 'Created' },
]

type Props = Readonly<{ suppliers: readonly Supplier[] }>

export function SupplierTable({ suppliers }: Props) {
  const { name, status, sortKey, sortDir, setSort } = useSupplierFilters()

  const displayed = [...suppliers]
    .filter(s => s.name.toLowerCase().includes(name.toLowerCase()))
    .filter(s => status === 'All' || s.status === status)
    .sort((a, b) =>
      sortDir === 'asc'
        ? a[sortKey].localeCompare(b[sortKey])
        : b[sortKey].localeCompare(a[sortKey]),
    )

  return (
    <table className="w-full border-collapse">
      <thead>
        <tr>
          {COLUMNS.map(col => (
            <th
              key={col.key}
              onClick={() => setSort(col.key)}
              className="text-left px-4 py-2 cursor-pointer hover:bg-gray-50 border-b select-none"
            >
              {col.label} {sortKey === col.key ? SORT_INDICATOR[sortDir] : ''}
            </th>
          ))}
        </tr>
      </thead>
      <tbody>
        {displayed.map(supplier => (
          <tr key={supplier.id} className="border-b hover:bg-gray-50">
            <td className="px-4 py-2">{supplier.name}</td>
            <td className="px-4 py-2">{supplier.status}</td>
            <td className="px-4 py-2">{supplier.country}</td>
            <td className="px-4 py-2">{supplier.createdAt}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
