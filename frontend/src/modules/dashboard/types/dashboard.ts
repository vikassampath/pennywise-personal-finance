export type DashboardSummary = {
  year: number
  month: number
  totalIncome: string
  totalExpenses: string
  netCashFlow: string
  savingsRate: string
  recordedNetBalance: string
  transactionCount: number
}
export type RecentTransaction = {
  id: string
  type: 'INCOME' | 'EXPENSE'
  amount: string
  categoryName: string
  description: string
  transactionDate: string
}
export type MonthlyPoint = { month: string; year: number; monthNumber: number; income: string; expenses: string; netCashFlow: string }
export type MonthlyTrend = { points: MonthlyPoint[] }
export type ExpenseBreakdownItem = { categoryId: string; categoryName: string; color: string; amount: string; percentage: string }
export type ExpenseBreakdown = { period: string; items: ExpenseBreakdownItem[]; totalExpenses: string }
