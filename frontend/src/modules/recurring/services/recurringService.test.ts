import { describe, expect, it, vi } from 'vitest'
import { listRecurring, recurringAction } from './recurringService'

vi.mock('../../../lib/apiClient', () => ({
  apiClient: {
    get: vi.fn(async () => ({ data: [
      { id: 'recurring-1', title: 'Rent', description: null, amount: '25000.00', type: 'EXPENSE', categoryId: 'category-1', categoryName: 'Housing', frequency: 'MONTHLY', interval: 1, startDate: '2026-11-01', nextExecutionDate: '2026-12-01', endDate: null, active: true },
    ] })),
    patch: vi.fn(async () => ({ data: { id: 'recurring-1', active: false } })),
    post: vi.fn(async () => ({ data: { id: 'recurring-1', active: true } })),
  },
}))

describe('recurringService', () => {
  it('loads recurring transactions', async () => {
    const result = await listRecurring()
    expect(result).toHaveLength(1)
    expect(result[0].frequency).toBe('MONTHLY')
  })
  it('sends pause and skip actions', async () => {
    expect((await recurringAction('recurring-1', 'pause')).active).toBe(false)
    expect((await recurringAction('recurring-1', 'skip')).active).toBe(true)
  })
})
