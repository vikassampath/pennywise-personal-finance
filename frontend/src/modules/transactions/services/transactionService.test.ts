import { describe, expect, it, vi } from 'vitest'
import { createTransaction, listTransactions } from './transactionService'

vi.mock('../../../lib/apiClient', () => ({
  apiClient: {
    post: vi.fn(async () => ({ data: { id: 'tx-1', amount: '125.50' } })),
    get: vi.fn(async () => ({ data: { content: [], totalElements: 0, totalPages: 0 } })),
  },
}))

describe('transactionService', () => {
  it('creates a transaction and preserves decimal amount', async () => {
    const result = await createTransaction({ type: 'EXPENSE', amount: '125.50', categoryId: '7e2df3f7-2c64-4cb7-bdf2-8bb17b7f2de1', description: 'Test', transactionDate: '2026-11-21' })
    expect(result.amount).toBe('125.50')
  })
  it('requests paginated transaction data', async () => {
    const result = await listTransactions({ page: 0, size: 20, transactionType: 'EXPENSE' })
    expect(result.content).toEqual([])
  })
})
