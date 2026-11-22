import { apiClient } from '../../../lib/apiClient'
import type { AnnualReport, MonthlyReport } from '../types/reports'
export type ReportRange={startDate:string;endDate:string}
export async function monthlyReport(range:ReportRange){const {data}=await apiClient.get<MonthlyReport>('/api/v1/reports/monthly',{params:range});return data}
export async function annualReport(range:ReportRange){const {data}=await apiClient.get<AnnualReport>('/api/v1/reports/annual',{params:range});return data}
export async function exportReport(report:string,range:ReportRange){const response=await apiClient.get('/api/v1/reports/export',{params:{report,...range},responseType:'blob'});return response.data as Blob}
