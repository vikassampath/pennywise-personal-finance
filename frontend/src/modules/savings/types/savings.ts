export type GoalStatus = 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'ARCHIVED'
export type SavingsGoal = { id: string; name: string; description: string | null; targetAmount: string; currentAmount: string; targetDate: string | null; status: GoalStatus }
export type GoalInput = { name: string; description?: string; targetAmount: string; targetDate?: string }
export type Contribution = { id: string; type: 'ADD' | 'WITHDRAW'; amount: string; note: string | null; createdAt: string }
export type ContributionPage = { content: Contribution[]; page: number; size: number; totalElements: number; totalPages: number }
