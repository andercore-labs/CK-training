export type SupplierStatus = 'All' | 'Active' | 'Inactive' | 'Pending'
export type ActiveStatus = Exclude<SupplierStatus, 'All'>
export type SortKey = 'name' | 'status' | 'country' | 'createdAt'
export type SortDirection = 'asc' | 'desc'

export type Supplier = Readonly<{
  id: string
  name: string
  status: ActiveStatus
  country: string
  createdAt: string
}>

export type FilterState = Readonly<{
  name: string
  status: SupplierStatus
  sortKey: SortKey
  sortDir: SortDirection
}>
