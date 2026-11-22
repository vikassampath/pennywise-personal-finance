import { apiClient } from '../../../lib/apiClient'
import type { BudgetPerformance, CashFlow, CategoryAnalysis, FinancialSummary, PeriodComparison, SavingsPerformance } from '../types/analytics'
export type DateRange={startDate:string;endDate:string}
async function get<T>(path:string,range:DateRange){const {data}=await apiClient.get<T>(path,{params:range});return data}
export const financialSummary=(range:DateRange)=>get<FinancialSummary>('/api/v1/analytics/financial-summary',range)
export const cashFlow=(range:DateRange,grouping?:string)=>apiClient.get<CashFlow>('/api/v1/analytics/cash-flow',{params:{...range,grouping}}).then(r=>r.data)
export const categorySpending=(range:DateRange,type='EXPENSE')=>apiClient.get<CategoryAnalysis>('/api/v1/analytics/category-spending',{params:{...range,type}}).then(r=>r.data)
export const periodComparison=(range:DateRange)=>get<PeriodComparison>('/api/v1/analytics/period-comparison',range)
export const budgetPerformance=(range:DateRange)=>get<BudgetPerformance>('/api/v1/analytics/budget-performance',range)
export const savingsPerformance=(range:DateRange)=>get<SavingsPerformance>('/api/v1/analytics/savings-performance',range)
