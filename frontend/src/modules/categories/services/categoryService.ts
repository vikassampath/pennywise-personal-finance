import { apiClient } from '../../../lib/apiClient'
import type { Category, CreateCategoryInput, UpdateCategoryInput } from '../types/category'

export async function listCategories(type?: 'INCOME' | 'EXPENSE'): Promise<Category[]> {
  const { data } = await apiClient.get<Category[]>('/api/v1/categories', { params: type ? { type } : undefined })
  return data
}
export async function createCategory(input: CreateCategoryInput): Promise<Category> {
  const { data } = await apiClient.post<Category>('/api/v1/categories', input)
  return data
}
export async function updateCategory(id: string, input: UpdateCategoryInput): Promise<Category> {
  const { data } = await apiClient.put<Category>(`/api/v1/categories/${id}`, input)
  return data
}
export async function deactivateCategory(id: string): Promise<void> {
  await apiClient.delete(`/api/v1/categories/${id}`)
}
