'use client';

import { useMemo, useState, useCallback } from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { useSuppliers } from '@/hooks/useSuppliers';
import type { Supplier, SupplierStatus } from '@/types/supplier';

type SortColumn = keyof Supplier;
type SortDirection = 'asc' | 'desc';

const STATUS_OPTIONS: Array<{ label: string; value: SupplierStatus | 'All' }> = [
  { label: 'All', value: 'All' },
  { label: 'Active', value: 'Active' },
  { label: 'Inactive', value: 'Inactive' },
  { label: 'Pending', value: 'Pending' },
];

function useDebounce<T>(value: T, delay: number): T {
  const [debounced, setDebounced] = useState(value);
  useMemo(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);
  return debounced;
}

export function SupplierTable() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const { suppliers, loading } = useSuppliers();

  const [searchInput, setSearchInput] = useState(searchParams.get('search') ?? '');
  const statusParam = (searchParams.get('status') ?? 'All') as SupplierStatus | 'All';
  const sortColumn = (searchParams.get('sort') ?? 'name') as SortColumn;
  const sortDirection = (searchParams.get('dir') ?? 'asc') as SortDirection;

  const debouncedSearch = useDebounce(searchInput, 300);

  const updateParams = useCallback(
    (updates: Record<string, string>) => {
      const params = new URLSearchParams(searchParams.toString());
      Object.entries(updates).forEach(([k, v]) => {
        if (v) params.set(k, v);
        else params.delete(k);
      });
      router.replace(`?${params.toString()}`);
    },
    [router, searchParams]
  );

  const handleSearchChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setSearchInput(e.target.value);
    updateParams({ search: e.target.value });
  };

  const handleStatusChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    updateParams({ status: e.target.value === 'All' ? '' : e.target.value });
  };

  const handleSort = (column: SortColumn) => {
    if (column === sortColumn) {
      updateParams({ sort: column, dir: sortDirection === 'asc' ? 'desc' : 'asc' });
    } else {
      updateParams({ sort: column, dir: 'asc' });
    }
  };

  const displayedSuppliers = useMemo(() => {
    let result = suppliers;

    if (debouncedSearch) {
      result = result.filter((s) =>
        s.name.toLowerCase().includes(debouncedSearch.toLowerCase())
      );
    }

    if (statusParam !== 'All') {
      result = result.filter((s) => s.status === statusParam);
    }

    result = [...result].sort((a, b) => {
      const aVal = a[sortColumn] ?? '';
      const bVal = b[sortColumn] ?? '';
      const cmp = String(aVal).localeCompare(String(bVal));
      return sortDirection === 'asc' ? cmp : -cmp;
    });

    return result;
  }, [suppliers, debouncedSearch, statusParam, sortColumn, sortDirection]);

  if (loading) {
    return <div className="p-4 text-gray-500">Loading suppliers...</div>;
  }

  const SortIcon = ({ column }: { column: SortColumn }) =>
    column === sortColumn ? (
      <span aria-hidden="true">{sortDirection === 'asc' ? ' ↑' : ' ↓'}</span>
    ) : null;

  const columns: Array<{ key: SortColumn; label: string }> = [
    { key: 'name', label: 'Name' },
    { key: 'status', label: 'Status' },
    { key: 'country', label: 'Country' },
    { key: 'createdAt', label: 'Created' },
  ];

  return (
    <div>
      <div className="flex gap-4 mb-4">
        <input
          type="text"
          placeholder="Search by name..."
          value={searchInput}
          onChange={handleSearchChange}
          className="border rounded px-3 py-2 text-sm w-64"
          aria-label="Search suppliers by name"
        />
        <select
          value={statusParam}
          onChange={handleStatusChange}
          className="border rounded px-3 py-2 text-sm"
          aria-label="Filter by status"
        >
          {STATUS_OPTIONS.map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>
      </div>

      <div className="overflow-x-auto">
        <table className="w-full text-sm text-left border-collapse">
          <thead className="bg-gray-50 border-b">
            <tr>
              {columns.map(({ key, label }) => (
                <th
                  key={key}
                  className="px-4 py-3 font-medium text-gray-600 cursor-pointer select-none hover:bg-gray-100"
                  onClick={() => handleSort(key)}
                  aria-sort={
                    sortColumn === key
                      ? sortDirection === 'asc'
                        ? 'ascending'
                        : 'descending'
                      : 'none'
                  }
                >
                  {label}
                  <SortIcon column={key} />
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {displayedSuppliers.length === 0 ? (
              <tr>
                <td colSpan={4} className="px-4 py-8 text-center text-gray-400">
                  No suppliers found
                </td>
              </tr>
            ) : (
              displayedSuppliers.map((supplier) => (
                <tr key={supplier.id} className="border-b hover:bg-gray-50">
                  <td className="px-4 py-3">{supplier.name}</td>
                  <td className="px-4 py-3">{supplier.status}</td>
                  <td className="px-4 py-3">{supplier.country}</td>
                  <td className="px-4 py-3">{supplier.createdAt}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
