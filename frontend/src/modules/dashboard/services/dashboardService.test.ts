import { describe, expect, it, vi } from 'vitest'
import { getDashboardSummary, getExpenseBreakdown } from './dashboardService'

vi.mock('../../../lib/apiClient', () => ({
  apiClient: {
    get: vi.fn(async (url: string) => ({
      data: url.includes('summary')
        ? { year: 2026, month: 11, totalIncome: '100000.00', totalExpenses: '30000.00', netCashFlow: '70000.00', savingsRate: '70.00', recordedNetBalance: '70000.00', transactionCount: 3 }
        : { period: '2026-11', items: [], totalExpenses: '0.00' },
    })),
  },
}))

describe('dashboardService', () => {
  it('loads real summary response fields', async () => {
    const result=await getDashboardSummary(2026,11)
    expect(result.totalIncome).toBe('100000.00')
    expect(result.savingsRate).toBe('70.00')
  })
  it('loads empty breakdown safely', async () => {
    const result=await getExpenseBreakdown(2026,11)
    expect(result.items).toEqual([])
    expect(result.totalExpenses).toBe('0.00')
  })
})
