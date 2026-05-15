'use client';

import { useState, useEffect } from 'react';
import type { Supplier } from '@/types/supplier';

const MOCK_SUPPLIERS: Supplier[] = [
  { id: '1', name: 'Acme Corp', status: 'Active', country: 'Germany', createdAt: '2024-01-15' },
  { id: '2', name: 'Globex Industries', status: 'Active', country: 'France', createdAt: '2024-02-20' },
  { id: '3', name: 'Initech Solutions', status: 'Inactive', country: 'Spain', createdAt: '2023-11-01' },
  { id: '4', name: 'Umbrella Logistics', status: 'Pending', country: 'Italy', createdAt: '2024-05-03' },
  { id: '5', name: 'Waystar Royco', status: 'Active', country: 'Germany', createdAt: '2024-03-10' },
  { id: '6', name: 'Soylent Green', status: 'Inactive', country: 'Netherlands', createdAt: '2023-08-22' },
  { id: '7', name: 'Pied Piper', status: 'Active', country: 'Austria', createdAt: '2024-04-18' },
  { id: '8', name: 'Hooli Tech', status: 'Active', country: 'Switzerland', createdAt: '2024-01-30' },
  { id: '9', name: 'Stark Industries', status: 'Pending', country: 'Germany', createdAt: '2024-06-01' },
  { id: '10', name: 'Wayne Enterprises', status: 'Active', country: 'Belgium', createdAt: '2024-02-14' },
  { id: '11', name: 'Dunder Mifflin', status: 'Inactive', country: 'Poland', createdAt: '2023-12-05' },
  { id: '12', name: 'Vandelay Industries', status: 'Active', country: 'France', createdAt: '2024-05-20' },
  { id: '13', name: 'Prestige Worldwide', status: 'Pending', country: 'Spain', createdAt: '2024-06-08' },
  { id: '14', name: 'Bluth Company', status: 'Inactive', country: 'Italy', createdAt: '2023-09-14' },
  { id: '15', name: 'Sterling Cooper', status: 'Active', country: 'Germany', createdAt: '2024-03-25' },
];

export function useSuppliers(): { suppliers: Supplier[]; loading: boolean } {
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const timer = setTimeout(() => setLoading(false), 300);
    return () => clearTimeout(timer);
  }, []);

  return { suppliers: MOCK_SUPPLIERS, loading };
}
