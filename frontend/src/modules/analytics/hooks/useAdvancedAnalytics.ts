import { useQuery } from '@tanstack/react-query'
import { budgetPerformance,cashFlow,categorySpending,financialSummary,periodComparison,savingsPerformance,type DateRange } from '../services/analyticsService'
export function useAdvancedAnalytics(range:DateRange,grouping?:string){
 const summary=useQuery({queryKey:['analytics','summary',range],queryFn:()=>financialSummary(range),enabled:Boolean(range.startDate&&range.endDate)})
 const cash=useQuery({queryKey:['analytics','cash-flow',range,grouping],queryFn:()=>cashFlow(range,grouping),enabled:Boolean(range.startDate&&range.endDate)})
 const categories=useQuery({queryKey:['analytics','categories',range],queryFn:()=>categorySpending(range,'EXPENSE'),enabled:Boolean(range.startDate&&range.endDate)})
 const comparison=useQuery({queryKey:['analytics','comparison',range],queryFn:()=>periodComparison(range),enabled:Boolean(range.startDate&&range.endDate)})
 const budgets=useQuery({queryKey:['analytics','budgets',range],queryFn:()=>budgetPerformance(range),enabled:Boolean(range.startDate&&range.endDate)})
 const savings=useQuery({queryKey:['analytics','savings',range],queryFn:()=>savingsPerformance(range),enabled:Boolean(range.startDate&&range.endDate)})
 return {summary,cash,categories,comparison,budgets,savings}
}
