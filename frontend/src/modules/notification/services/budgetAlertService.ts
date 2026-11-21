import { apiClient } from '../../../lib/apiClient'
import type { BudgetAlertPage } from '../types/budgetAlert'

export async function listBudgetAlerts(unreadOnly=false):Promise<BudgetAlertPage> {
  const {data}=await apiClient.get<BudgetAlertPage>('/api/v1/budget-alerts',{params:{unreadOnly}})
  return data
}
export async function markBudgetAlertRead(id:string):Promise<void> {
  await apiClient.patch(`/api/v1/budget-alerts/${id}/read`)
}
