export type SupplierStatus = 'Active' | 'Inactive' | 'Pending';

export interface Supplier {
  id: string;
  name: string;
  status: SupplierStatus;
  country: string;
  createdAt: string;
}
