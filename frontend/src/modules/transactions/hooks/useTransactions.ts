import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createTransaction, deleteTransaction, listTransactions, updateTransaction } from '../services/transactionService'
import type { TransactionFilters, TransactionInput } from '../types/transaction'

export const transactionKeys = { all: ['transactions'] as const, page: (filters: TransactionFilters) => ['transactions', filters] as const }
export function useTransactions(filters: TransactionFilters) {
  return useQuery({ queryKey: transactionKeys.page(filters), queryFn: () => listTransactions(filters) })
}
export function useCreateTransaction() {
  const client = useQueryClient()
  return useMutation({ mutationFn: createTransaction, onSuccess: () => {
    client.invalidateQueries({ queryKey: transactionKeys.all })
    client.invalidateQueries({ queryKey: ['dashboard'] })
    client.invalidateQueries({ queryKey: ['analytics'] })
    client.invalidateQueries({ queryKey: ['budgets'] })
    client.invalidateQueries({ queryKey: ['budget-alerts'] })
  } })
}
export function useUpdateTransaction() {
  const client = useQueryClient()
  return useMutation({ mutationFn: ({ id, input }: { id: string; input: TransactionInput }) => updateTransaction(id, input), onSuccess: () => {
    client.invalidateQueries({ queryKey: transactionKeys.all })
    client.invalidateQueries({ queryKey: ['dashboard'] })
    client.invalidateQueries({ queryKey: ['analytics'] })
    client.invalidateQueries({ queryKey: ['budgets'] })
    client.invalidateQueries({ queryKey: ['budget-alerts'] })
  } })
}
export function useDeleteTransaction() {
  const client = useQueryClient()
  return useMutation({ mutationFn: deleteTransaction, onSuccess: () => {
    client.invalidateQueries({ queryKey: transactionKeys.all })
    client.invalidateQueries({ queryKey: ['dashboard'] })
    client.invalidateQueries({ queryKey: ['analytics'] })
    client.invalidateQueries({ queryKey: ['budgets'] })
    client.invalidateQueries({ queryKey: ['budget-alerts'] })
  } })
}
