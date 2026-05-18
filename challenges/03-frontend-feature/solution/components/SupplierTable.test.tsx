import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { SupplierTable } from './SupplierTable';

// Mock Next.js navigation
const mockReplace = jest.fn();
jest.mock('next/navigation', () => ({
  useRouter: () => ({ replace: mockReplace }),
  useSearchParams: () => new URLSearchParams(),
}));

// Mock useSuppliers
jest.mock('@/hooks/useSuppliers', () => ({
  useSuppliers: () => ({
    loading: false,
    suppliers: [
      { id: '1', name: 'Acme Corp', status: 'Active', country: 'Germany', createdAt: '2024-01-15' },
      { id: '2', name: 'Globex', status: 'Inactive', country: 'France', createdAt: '2024-02-20' },
      { id: '3', name: 'Initech', status: 'Pending', country: 'Spain', createdAt: '2023-11-01' },
    ],
  }),
}));

describe('SupplierTable', () => {
  beforeEach(() => mockReplace.mockClear());

  it('renders all suppliers by default', () => {
    render(<SupplierTable />);
    expect(screen.getByText('Acme Corp')).toBeInTheDocument();
    expect(screen.getByText('Globex')).toBeInTheDocument();
    expect(screen.getByText('Initech')).toBeInTheDocument();
  });

  it('filters by name search', async () => {
    render(<SupplierTable />);
    await userEvent.type(screen.getByPlaceholderText('Search by name...'), 'acme');
    await waitFor(() => {
      expect(screen.getByText('Acme Corp')).toBeInTheDocument();
      expect(screen.queryByText('Globex')).not.toBeInTheDocument();
    });
  });

  it('shows no results message when search matches nothing', async () => {
    render(<SupplierTable />);
    await userEvent.type(screen.getByPlaceholderText('Search by name...'), 'zzz-no-match');
    await waitFor(() => {
      expect(screen.getByText('No suppliers found')).toBeInTheDocument();
    });
  });

  it('updates URL params when status filter changes', async () => {
    render(<SupplierTable />);
    await userEvent.selectOptions(screen.getByLabelText('Filter by status'), 'Active');
    expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('status=Active'));
  });

  it('column header click updates sort params', async () => {
    render(<SupplierTable />);
    await userEvent.click(screen.getByText('Country'));
    expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('sort=country'));
  });
});
