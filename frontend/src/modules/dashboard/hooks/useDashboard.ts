import { useQuery } from '@tanstack/react-query'
import { getDashboardSummary, getExpenseBreakdown, getMonthlyTrend, getRecentTransactions } from '../services/dashboardService'

export const dashboardKeys = {
  summary: (year: number, month: number) => ['dashboard', 'summary', year, month] as const,
  recent: (limit: number) => ['dashboard', 'recent', limit] as const,
  trend: (months: number) => ['analytics', 'monthly-trend', months] as const,
  breakdown: (year: number, month: number) => ['analytics', 'expense-breakdown', year, month] as const,
}
export function useDashboardSummary(year: number, month: number) {
  return useQuery({ queryKey: dashboardKeys.summary(year, month), queryFn: () => getDashboardSummary(year, month) })
}
export function useRecentTransactions(limit = 5) {
  return useQuery({ queryKey: dashboardKeys.recent(limit), queryFn: () => getRecentTransactions(limit) })
}
export function useMonthlyTrend(months = 6) {
  return useQuery({ queryKey: dashboardKeys.trend(months), queryFn: () => getMonthlyTrend(months) })
}
export function useExpenseBreakdown(year: number, month: number) {
  return useQuery({ queryKey: dashboardKeys.breakdown(year, month), queryFn: () => getExpenseBreakdown(year, month) })
}
