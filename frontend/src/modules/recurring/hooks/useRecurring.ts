import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createRecurring, listRecurring, recurringAction, updateRecurring } from '../services/recurringService'
import type { RecurringInput } from '../types/recurring'
export const recurringKeys={all:['recurring-transactions'] as const}
export function useRecurring(){return useQuery({queryKey:recurringKeys.all,queryFn:listRecurring})}
export function useCreateRecurring(){const client=useQueryClient();return useMutation({mutationFn:(input:RecurringInput)=>createRecurring(input),onSuccess:()=>client.invalidateQueries({queryKey:recurringKeys.all})})}
export function useUpdateRecurring(){const client=useQueryClient();return useMutation({mutationFn:({id,input}:{id:string;input:RecurringInput})=>updateRecurring(id,input),onSuccess:()=>client.invalidateQueries({queryKey:recurringKeys.all})})}
export function useRecurringAction(){const client=useQueryClient();return useMutation({mutationFn:({id,action}:{id:string;action:'pause'|'resume'|'skip'})=>recurringAction(id,action),onSuccess:()=>client.invalidateQueries({queryKey:recurringKeys.all})})}
