import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { SupplierTable } from '../_components/SupplierTable'
import { SupplierFilters } from '../_components/SupplierFilters'
import type { Supplier } from '../types'

const mockReplace = jest.fn()
let mockSearchParams = new URLSearchParams()

jest.mock('next/navigation', () => ({
  useSearchParams: () => mockSearchParams,
  useRouter: () => ({ replace: mockReplace }),
}))

const SUPPLIERS: Supplier[] = [
  { id: '1', name: 'Acme Corp', status: 'Active', country: 'DE', createdAt: '2024-01-15' },
  { id: '2', name: 'Beta GmbH', status: 'Inactive', country: 'FR', createdAt: '2024-02-20' },
  { id: '3', name: 'Gamma Ltd', status: 'Pending', country: 'US', createdAt: '2024-03-10' },
]

beforeEach(() => {
  mockSearchParams = new URLSearchParams()
  mockReplace.mockClear()
})

describe('SupplierTable columns', () => {
  it('renders all 4 column headers', () => {
    // Given
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // Then
    expect(screen.getByRole('columnheader', { name: /name/i })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: /status/i })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: /country/i })).toBeInTheDocument()
    expect(screen.getByRole('columnheader', { name: /created/i })).toBeInTheDocument()
  })
})

describe('SupplierTable filtering', () => {
  it('shows only rows matching the name URL param', () => {
    // Given
    mockSearchParams = new URLSearchParams({ name: 'acme' })

    // When
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // Then
    expect(screen.getByText('Acme Corp')).toBeInTheDocument()
    expect(screen.queryByText('Beta GmbH')).not.toBeInTheDocument()
    expect(screen.queryByText('Gamma Ltd')).not.toBeInTheDocument()
  })

  it('shows only rows matching the status URL param', () => {
    // Given
    mockSearchParams = new URLSearchParams({ status: 'Active' })

    // When
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // Then
    expect(screen.getByText('Acme Corp')).toBeInTheDocument()
    expect(screen.queryByText('Beta GmbH')).not.toBeInTheDocument()
  })

  it('shows all rows when status is All', () => {
    // Given — default (no status param)
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // Then
    expect(screen.getByText('Acme Corp')).toBeInTheDocument()
    expect(screen.getByText('Beta GmbH')).toBeInTheDocument()
    expect(screen.getByText('Gamma Ltd')).toBeInTheDocument()
  })
})

describe('SupplierTable sorting', () => {
  it('shows asc indicator on the active sort column', () => {
    // Given
    mockSearchParams = new URLSearchParams({ sortKey: 'name', sortDir: 'asc' })

    // When
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // Then
    expect(screen.getByRole('columnheader', { name: /name/i })).toHaveTextContent('↑')
  })

  it('writes sortKey and sortDir to URL when clicking a column header', async () => {
    // Given
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // When
    await userEvent.click(screen.getByRole('columnheader', { name: /status/i }))

    // Then
    expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('sortKey=status'))
    expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('sortDir=asc'))
  })

  it('toggles sortDir to desc when clicking the active sort column again', async () => {
    // Given
    mockSearchParams = new URLSearchParams({ sortKey: 'name', sortDir: 'asc' })
    render(<SupplierTable suppliers={SUPPLIERS} />)

    // When
    await userEvent.click(screen.getByRole('columnheader', { name: /name/i }))

    // Then
    expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('sortDir=desc'))
  })
})

describe('SupplierFilters URL integration', () => {
  it('writes name param to URL after debounce', async () => {
    // Given
    render(<SupplierFilters />)

    // When
    await userEvent.type(screen.getByRole('textbox', { name: /search by name/i }), 'acme')

    // Then — waitFor polls until the 300ms debounce fires
    await waitFor(
      () => expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('name=acme')),
      { timeout: 500 },
    )
  })

  it('writes status param to URL when selecting a status', async () => {
    // Given
    render(<SupplierFilters />)

    // When
    await userEvent.selectOptions(
      screen.getByRole('combobox', { name: /filter by status/i }),
      'Active',
    )

    // Then
    expect(mockReplace).toHaveBeenCalledWith(expect.stringContaining('status=Active'))
  })
})
