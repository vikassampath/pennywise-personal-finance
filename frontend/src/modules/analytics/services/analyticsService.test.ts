import { describe,expect,it,vi } from 'vitest'
import { financialSummary,cashFlow } from './analyticsService'

vi.mock('../../../lib/apiClient',()=>({apiClient:{get:vi.fn(async(path:string)=>({data:path.includes('cash-flow')?
 {grouping:'MONTHLY',startDate:'2026-11-01',endDate:'2026-11-30',points:[{period:'2026-11',income:'100.00',expenses:'40.00',netCashFlow:'60.00'}]}:
 {startDate:'2026-11-01',endDate:'2026-11-30',totalIncome:'100.00',totalExpenses:'40.00',netCashFlow:'60.00',savingsAmount:'60.00',savingsRate:'60.00',averageDailySpending:'1.33',averageMonthlyIncome:'100.00',averageMonthlyExpenses:'40.00',highestExpense:'40.00',transactionCount:2,incomeExpenseRatio:'250.00'}}))}}))

describe('analyticsService',()=>{
 const range={startDate:'2026-11-01',endDate:'2026-11-30'}
 it('loads real financial summary fields',async()=>{const summary=await financialSummary(range);expect(summary.totalIncome).toBe('100.00');expect(summary.savingsRate).toBe('60.00')})
 it('loads cash flow chart data',async()=>{const flow=await cashFlow(range,'MONTHLY');expect(flow.points[0].netCashFlow).toBe('60.00')})
})
