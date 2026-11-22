import { describe, expect, it, vi } from 'vitest'
import { listGoals, contribute } from './savingsService'

vi.mock('../../../lib/apiClient', () => ({
  apiClient: {
    get: vi.fn(async () => ({ data: [
      { id: 'goal-1', name: 'Emergency fund', description: null, targetAmount: '100000.00', currentAmount: '25000.00', targetDate: '2026-12-31', status: 'ACTIVE' },
    ] })),
    post: vi.fn(async () => ({ data: { id: 'goal-1', name: 'Emergency fund', description: null, targetAmount: '100000.00', currentAmount: '26000.00', targetDate: '2026-12-31', status: 'ACTIVE' } })),
  },
}))

describe('savingsService', () => {
  it('loads real savings goal response data', async () => {
    const goals = await listGoals()
    expect(goals).toHaveLength(1)
    expect(goals[0].currentAmount).toBe('25000.00')
  })
  it('submits an owned goal contribution', async () => {
    const result = await contribute('goal-1', '1000.00', 'Monthly savings', false)
    expect(result.currentAmount).toBe('26000.00')
  })
})
