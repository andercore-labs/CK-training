'use client'

import type { Supplier } from '@/app/dashboard/suppliers/types'

const MOCK_SUPPLIERS: readonly Supplier[] = [
  { id: '1', name: 'Acme Corp', status: 'Active', country: 'DE', createdAt: '2024-01-15' },
  { id: '2', name: 'Beta GmbH', status: 'Inactive', country: 'FR', createdAt: '2024-02-20' },
  { id: '3', name: 'Gamma Ltd', status: 'Pending', country: 'US', createdAt: '2024-03-10' },
  { id: '4', name: 'Delta AG', status: 'Active', country: 'CH', createdAt: '2024-04-05' },
]

export const useSuppliers = (): readonly Supplier[] => MOCK_SUPPLIERS
