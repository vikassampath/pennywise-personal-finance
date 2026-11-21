import { describe,expect,it,vi } from 'vitest'
import { getBudgetSummary } from './budgetService'

vi.mock('../../../lib/apiClient',()=>({apiClient:{get:vi.fn(async()=>({data:{
  year:2026,month:11,totalSpending:'2100.00',overallBudgetLimit:'10000.00',
  overallBudgetUtilization:'21.00',remainingOverallBudget:'7900.00',
  categoryBudgets:[{id:'budget-1',categoryId:'category-1',categoryName:'Food & Dining',type:'CATEGORY',
    month:'2026-11-01',amountLimit:'2000.00',currency:'INR',actualSpending:'2100.00',
    remaining:'-100.00',utilizationPercentage:'105.00',status:'EXCEEDED'}],
  warningCount:0,exceededCount:1
}}))}}))

describe('budgetService',()=>{
  it('loads overspent budget summary',async()=>{
    const result=await getBudgetSummary(2026,11)
    expect(result.categoryBudgets[0].status).toBe('EXCEEDED')
    expect(result.categoryBudgets[0].remaining).toBe('-100.00')
  })
})
