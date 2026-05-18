import { Suspense } from 'react'
import type { Metadata } from 'next'
import { SuppliersView } from './_components/SuppliersView'

export const metadata: Metadata = {
  title: 'Suppliers — Dashboard',
}

export default function SuppliersPage() {
  return (
    <main className="p-6">
      <h1 className="text-2xl font-bold mb-6">Suppliers</h1>
      <Suspense fallback={<p>Loading suppliers…</p>}>
        <SuppliersView />
      </Suspense>
    </main>
  )
}
