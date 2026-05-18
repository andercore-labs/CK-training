'use client'

import { useSuppliers } from '@/hooks/useSuppliers'
import { SupplierFilters } from './SupplierFilters'
import { SupplierTable } from './SupplierTable'

export function SuppliersView() {
  const suppliers = useSuppliers()

  return (
    <>
      <SupplierFilters />
      <SupplierTable suppliers={suppliers} />
    </>
  )
}
