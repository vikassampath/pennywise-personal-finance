import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { contribute, createGoal, deleteGoal, goalAction, history, listGoals, updateGoal } from '../services/savingsService'
import type { GoalInput } from '../types/savings'
export const savingsKeys = { all: ['savings-goals'] as const, history: (id: string) => ['savings-goals', id, 'history'] as const }
export function useSavingsGoals() { return useQuery({ queryKey: savingsKeys.all, queryFn: listGoals }) }
function refresh(client: ReturnType<typeof useQueryClient>) { return () => client.invalidateQueries({ queryKey: savingsKeys.all }) }
export function useCreateGoal() { const client=useQueryClient(); return useMutation({ mutationFn: createGoal, onSuccess: refresh(client) }) }
export function useUpdateGoal() { const client=useQueryClient(); return useMutation({ mutationFn: ({ id, input }: { id: string; input: GoalInput }) => updateGoal(id,input), onSuccess: refresh(client) }) }
export function useDeleteGoal() { const client=useQueryClient(); return useMutation({ mutationFn: deleteGoal, onSuccess: refresh(client) }) }
export function useGoalAction() { const client=useQueryClient(); return useMutation({ mutationFn: ({ id, action }: { id: string; action: 'pause'|'resume'|'archive' }) => goalAction(id,action), onSuccess: refresh(client) }) }
export function useContribute() { const client=useQueryClient(); return useMutation({ mutationFn: ({ id, amount, note, withdraw }: { id:string; amount:string; note:string; withdraw?:boolean }) => contribute(id,amount,note,withdraw), onSuccess: (_data, variables) => { void client.invalidateQueries({ queryKey: savingsKeys.all }); void client.invalidateQueries({ queryKey: savingsKeys.history(variables.id) }) } }) }
export function useContributionHistory(id: string) { return useQuery({ queryKey: savingsKeys.history(id), queryFn: () => history(id), enabled: Boolean(id) }) }
