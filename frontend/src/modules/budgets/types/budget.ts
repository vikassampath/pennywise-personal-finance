export type BudgetStatus = 'ON_TRACK' | 'WARNING' | 'EXCEEDED'
export type Budget = {
  id: string
  categoryId: string | null
  categoryName: string | null
  type: 'OVERALL' | 'CATEGORY'
  month: string
  amountLimit: string
  currency: string
  actualSpending: string
  remaining: string
  utilizationPercentage: string
  status: BudgetStatus
}
export type BudgetSummary = {
  year: number
  month: number
  totalSpending: string
  overallBudgetLimit: string
  overallBudgetUtilization: string
  remainingOverallBudget: string
  categoryBudgets: Budget[]
  warningCount: number
  exceededCount: number
}
export type BudgetInput = { amountLimit: string; year: number; month: number; categoryId?: string }
