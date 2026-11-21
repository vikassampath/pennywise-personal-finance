import { describe, expect, it, vi } from 'vitest'
import { listCategories } from './categoryService'

vi.mock('../../../lib/apiClient', () => ({
  apiClient: {
    get: vi.fn(async () => ({ data: [
      { id: 'cat-1', name: 'Salary', type: 'INCOME', active: true, color: '#059669', icon: 'circle' },
    ] })),
  },
}))

describe('categoryService', () => {
  it('loads income categories', async () => {
    const categories = await listCategories('INCOME')
    expect(categories).toHaveLength(1)
    expect(categories[0].type).toBe('INCOME')
  })
})
