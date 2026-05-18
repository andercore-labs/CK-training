'use client'

import { useCallback, useEffect, useState } from 'react'
import { useSupplierFilters } from '@/hooks/useSupplierFilters'
import type { SupplierStatus } from '@/app/dashboard/suppliers/types'

const STATUSES: readonly SupplierStatus[] = ['All', 'Active', 'Inactive', 'Pending']
const DEBOUNCE_MS = 300

export function SupplierFilters() {
  const { name, status, setName, setStatus } = useSupplierFilters()
  const [localName, setLocalName] = useState(name)

  useEffect(() => {
    const timerId = setTimeout(() => setName(localName), DEBOUNCE_MS)
    return () => clearTimeout(timerId)
  }, [localName, setName])

  const handleStatusChange = useCallback(
    (e: React.ChangeEvent<HTMLSelectElement>) =>
      setStatus(e.target.value as SupplierStatus),
    [setStatus],
  )

  return (
    <div className="flex gap-4 mb-4">
      <input
        type="text"
        aria-label="Search by name"
        placeholder="Search by name"
        value={localName}
        onChange={e => setLocalName(e.target.value)}
        className="border rounded px-3 py-2 flex-1"
      />
      <select
        aria-label="Filter by status"
        value={status}
        onChange={handleStatusChange}
        className="border rounded px-3 py-2"
      >
        {STATUSES.map(s => (
          <option key={s} value={s}>
            {s}
          </option>
        ))}
      </select>
    </div>
  )
}
