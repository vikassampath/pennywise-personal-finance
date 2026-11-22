import { apiClient } from '../../../lib/apiClient'
import type { RecurringInput, RecurringTransaction } from '../types/recurring'
export async function listRecurring(){const {data}=await apiClient.get<RecurringTransaction[]>('/api/v1/recurring-transactions');return data}
export async function createRecurring(input:RecurringInput){const {data}=await apiClient.post<RecurringTransaction>('/api/v1/recurring-transactions',input);return data}
export async function updateRecurring(id:string,input:RecurringInput){const {data}=await apiClient.put<RecurringTransaction>(`/api/v1/recurring-transactions/${id}`,input);return data}
export async function recurringAction(id:string,action:'pause'|'resume'|'skip'){const {data}=await apiClient[ action==='skip'?'post':'patch']<RecurringTransaction>(`/api/v1/recurring-transactions/${id}/${action}`);return data}
