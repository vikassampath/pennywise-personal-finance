import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createCategory, deactivateCategory, listCategories, updateCategory } from '../services/categoryService'
import type { CategoryType } from '../types/category'

export const categoryKeys = { all: ['categories'] as const, type: (type?: CategoryType) => ['categories', type] as const }
export function useCategories(type?: CategoryType) {
  return useQuery({ queryKey: categoryKeys.type(type), queryFn: () => listCategories(type) })
}
export function useCreateCategory() {
  const client = useQueryClient()
  return useMutation({ mutationFn: createCategory, onSuccess: () => client.invalidateQueries({ queryKey: categoryKeys.all }) })
}
export function useUpdateCategory() {
  const client = useQueryClient()
  return useMutation({ mutationFn: ({ id, input }: { id: string; input: Parameters<typeof updateCategory>[1] }) => updateCategory(id, input), onSuccess: () => client.invalidateQueries({ queryKey: categoryKeys.all }) })
}
export function useDeactivateCategory() {
  const client = useQueryClient()
  return useMutation({ mutationFn: deactivateCategory, onSuccess: () => client.invalidateQueries({ queryKey: categoryKeys.all }) })
}
