'use client';

import { useSuppliers } from '@/hooks/useSuppliers';
import type { Supplier } from '@/types/supplier';

// TODO (CKT-4): This component renders all suppliers with no filtering or sorting.
// Your task is to add:
// 1. A text search input that filters suppliers by name (debounced 300ms)
// 2. A status dropdown: All | Active | Inactive | Pending
// 3. Sortable column headers (click to toggle asc/desc)
// 4. Filter + sort state persisted in URL query params
// 5. "No suppliers found" message when results are empty
//
// Use the production-code-recipe skill: /typescript-services:production-code-recipe
// Then write tests with: /typescript-services:test-code-recipe

export function SupplierTable() {
  const { suppliers, loading } = useSuppliers();

  if (loading) {
    return <div className="p-4 text-gray-500">Loading suppliers...</div>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm text-left border-collapse">
        <thead className="bg-gray-50 border-b">
          <tr>
            <th className="px-4 py-3 font-medium text-gray-600">Name</th>
            <th className="px-4 py-3 font-medium text-gray-600">Status</th>
            <th className="px-4 py-3 font-medium text-gray-600">Country</th>
            <th className="px-4 py-3 font-medium text-gray-600">Created</th>
          </tr>
        </thead>
        <tbody>
          {suppliers.map((supplier: Supplier) => (
            <tr key={supplier.id} className="border-b hover:bg-gray-50">
              <td className="px-4 py-3">{supplier.name}</td>
              <td className="px-4 py-3">{supplier.status}</td>
              <td className="px-4 py-3">{supplier.country}</td>
              <td className="px-4 py-3">{supplier.createdAt}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
