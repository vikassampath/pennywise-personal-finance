import { apiClient } from '../../../lib/apiClient'
import type { Transaction, TransactionInput, TransactionPage, TransactionFilters } from '../types/transaction'

export async function listTransactions(filters: TransactionFilters): Promise<TransactionPage> {
  const { data } = await apiClient.get<TransactionPage>('/api/v1/transactions', { params: filters })
  return data
}
export async function createTransaction(input: TransactionInput): Promise<Transaction> {
  const { data } = await apiClient.post<Transaction>('/api/v1/transactions', { ...input, amount: input.amount })
  return data
}
export async function updateTransaction(id: string, input: TransactionInput): Promise<Transaction> {
  const { data } = await apiClient.put<Transaction>(`/api/v1/transactions/${id}`, input)
  return data
}
export async function deleteTransaction(id: string): Promise<void> {
  await apiClient.delete(`/api/v1/transactions/${id}`)
}
