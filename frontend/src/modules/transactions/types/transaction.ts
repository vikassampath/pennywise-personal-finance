export type TransactionType = 'INCOME' | 'EXPENSE'
export type Transaction = { id: string; type: TransactionType; amount: string; categoryId: string; categoryName: string; description: string; notes: string | null; transactionDate: string }
export type TransactionInput = { type: TransactionType; amount: string; categoryId: string; description: string; notes?: string; transactionDate: string }
export type TransactionPage = { content: Transaction[]; page: number; size: number; totalElements: number; totalPages: number; first: boolean; last: boolean }
export type TransactionFilters = { page: number; size: number; transactionType?: TransactionType; categoryId?: string; fromDate?: string; toDate?: string; search?: string }
