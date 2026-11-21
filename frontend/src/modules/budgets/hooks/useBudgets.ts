import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createBudget, deleteBudget, getBudgetSummary, listBudgets, updateBudget } from '../services/budgetService'
import type { BudgetInput } from '../types/budget'

export const budgetKeys = {
  all: ['budgets'] as const,
  summary: (year:number,month:number) => ['budgets','summary',year,month] as const,
  list: (year:number,month:number) => ['budgets','list',year,month] as const,
}
export function useBudgets(year:number,month:number) {
  return useQuery({ queryKey:budgetKeys.list(year,month),queryFn:()=>listBudgets(year,month) })
}
export function useBudgetSummary(year:number,month:number) {
  return useQuery({ queryKey:budgetKeys.summary(year,month),queryFn:()=>getBudgetSummary(year,month) })
}
export function useSaveBudget() {
  const client=useQueryClient()
  return useMutation({
    mutationFn: ({id,input}:{id?:string;input:BudgetInput})=>id?updateBudget(id,input):createBudget(input),
    onSuccess:()=>{void client.invalidateQueries({queryKey:budgetKeys.all})}
  })
}
export function useDeleteBudget() {
  const client=useQueryClient()
  return useMutation({mutationFn:deleteBudget,onSuccess:()=>{void client.invalidateQueries({queryKey:budgetKeys.all})}})
}
