import { describe,expect,it,vi } from 'vitest'
import { monthlyReport } from './reportService'

vi.mock('../../../lib/apiClient',()=>({apiClient:{get:vi.fn(async()=>({data:{startDate:'2026-11-01',endDate:'2026-11-30',income:'100.00',expenses:'40.00',netCashFlow:'60.00',savingsRate:'60.00',categories:[],transactionCount:2}}))}}))
describe('reportService',()=>{it('loads monthly report preview',async()=>{const report=await monthlyReport({startDate:'2026-11-01',endDate:'2026-11-30'});expect(report.netCashFlow).toBe('60.00');expect(report.transactionCount).toBe(2)})})
