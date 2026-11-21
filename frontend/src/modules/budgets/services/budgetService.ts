import { apiClient } from '../../../lib/apiClient'
import type { Budget, BudgetInput, BudgetSummary } from '../types/budget'

export async function listBudgets(year: number, month: number): Promise<Budget[]> {
  const { data } = await apiClient.get<Budget[]>('/api/v1/budgets', { params: { year, month } })
  return data
}
export async function getBudgetSummary(year: number, month: number): Promise<BudgetSummary> {
  const { data } = await apiClient.get<BudgetSummary>('/api/v1/budgets/summary', { params: { year, month } })
  return data
}
export async function createBudget(input: BudgetInput): Promise<Budget> {
  const { data } = await apiClient.post<Budget>('/api/v1/budgets', input)
  return data
}
export async function updateBudget(id: string, input: BudgetInput): Promise<Budget> {
  const { data } = await apiClient.put<Budget>(`/api/v1/budgets/${id}`, input)
  return data
}
export async function deleteBudget(id: string): Promise<void> {
  await apiClient.delete(`/api/v1/budgets/${id}`)
}
