import { useMutation,useQuery,useQueryClient } from '@tanstack/react-query'
import { listBudgetAlerts,markBudgetAlertRead } from '../services/budgetAlertService'

export const alertKeys={all:['budget-alerts'] as const}
export function useBudgetAlerts(unreadOnly=false) {
  return useQuery({queryKey:[...alertKeys.all,unreadOnly],queryFn:()=>listBudgetAlerts(unreadOnly)})
}
export function useMarkBudgetAlertRead() {
  const client=useQueryClient()
  return useMutation({mutationFn:markBudgetAlertRead,onSuccess:()=>{void client.invalidateQueries({queryKey:alertKeys.all})}})
}
