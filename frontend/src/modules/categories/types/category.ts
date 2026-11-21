export type CategoryType = 'INCOME' | 'EXPENSE'
export type Category = { id: string; name: string; type: CategoryType; active: boolean; color: string; icon: string }
export type CreateCategoryInput = { name: string; type: CategoryType; color: string; icon: string }
export type UpdateCategoryInput = { name: string; color: string; icon: string }
