import { apiClient } from '../../../lib/apiClient'
import type { ContributionPage, GoalInput, SavingsGoal } from '../types/savings'
export async function listGoals() { const { data } = await apiClient.get<SavingsGoal[]>('/api/v1/savings-goals'); return data }
export async function createGoal(input: GoalInput) { const { data } = await apiClient.post<SavingsGoal>('/api/v1/savings-goals', input); return data }
export async function updateGoal(id: string, input: GoalInput) { const { data } = await apiClient.put<SavingsGoal>(`/api/v1/savings-goals/${id}`, input); return data }
export async function deleteGoal(id: string) { await apiClient.delete(`/api/v1/savings-goals/${id}`) }
export async function goalAction(id: string, action: 'pause'|'resume'|'archive') { const { data } = await apiClient.patch<SavingsGoal>(`/api/v1/savings-goals/${id}/${action}`); return data }
export async function contribute(id: string, amount: string, note: string, withdraw = false) { const { data } = await apiClient.post<SavingsGoal>(`/api/v1/savings-goals/${id}/${withdraw ? 'withdrawals' : 'contributions'}`, { amount, note }); return data }
export async function history(id: string) { const { data } = await apiClient.get<ContributionPage>(`/api/v1/savings-goals/${id}/contributions`); return data }
