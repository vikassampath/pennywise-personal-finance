import { apiClient } from '../../../lib/apiClient'
import type { DashboardSummary, ExpenseBreakdown, MonthlyTrend, RecentTransaction } from '../types/dashboard'

export async function getDashboardSummary(year: number, month: number): Promise<DashboardSummary> {
  const { data } = await apiClient.get<DashboardSummary>('/api/v1/dashboard/summary', { params: { year, month } })
  return data
}
export async function getRecentTransactions(limit = 5): Promise<RecentTransaction[]> {
  const { data } = await apiClient.get<RecentTransaction[]>('/api/v1/dashboard/recent-transactions', { params: { limit } })
  return data
}
export async function getMonthlyTrend(months = 6): Promise<MonthlyTrend> {
  const { data } = await apiClient.get<MonthlyTrend>('/api/v1/analytics/monthly-trend', { params: { months } })
  return data
}
export async function getExpenseBreakdown(year: number, month: number): Promise<ExpenseBreakdown> {
  const { data } = await apiClient.get<ExpenseBreakdown>('/api/v1/analytics/expense-breakdown', { params: { year, month } })
  return data
}
