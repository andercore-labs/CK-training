import { SupplierTable } from '@/components/SupplierTable';

export default function DashboardPage() {
  return (
    <main className="p-8">
      <h1 className="text-2xl font-semibold mb-6 text-gray-900">Supplier Dashboard</h1>
      <SupplierTable />
    </main>
  );
}
