import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useCategories } from '../../categories/hooks/useCategories'
import { useBudgets,useBudgetSummary,useDeleteBudget,useSaveBudget } from '../hooks/useBudgets'

const inr=new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR'})
type BudgetFormValues={amountLimit:string;year:number;month:number;categoryId?:string}
const schema=z.object({amountLimit:z.string().regex(/^(?:0*[1-9]\d*)(?:\.\d{1,2})?$|^0*\d+\.\d{1,2}$/),year:z.number().min(2000).max(2100),month:z.number().min(1).max(12),categoryId:z.string().optional()})
export function BudgetsPage(){
  const now=new Date();const [year,setYear]=useState(now.getFullYear());const [month,setMonth]=useState(now.getMonth()+1)
  const [kind,setKind]=useState<'OVERALL'|'CATEGORY'>('OVERALL')
  const budgets=useBudgets(year,month);const summary=useBudgetSummary(year,month)
  const categories=useCategories('EXPENSE');const save=useSaveBudget();const remove=useDeleteBudget()
  const form=useForm<BudgetFormValues>({resolver:zodResolver(schema),defaultValues:{amountLimit:'',year,month,categoryId:''}})
  const months=['January','February','March','April','May','June','July','August','September','October','November','December']
  function submit(input:BudgetFormValues){
    save.mutate({input:{...input,year,month,amountLimit:String(input.amountLimit),categoryId:kind==='OVERALL'?undefined:input.categoryId||undefined}})
  }
  return <section>
    <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between"><h1 className="text-2xl font-semibold">Monthly budgets</h1><div className="flex gap-2"><select aria-label="Budget month" value={month} onChange={event=>setMonth(Number(event.target.value))} className="rounded border border-slate-700 bg-slate-900 px-3 py-2">{months.map((name,index)=><option value={index+1} key={name}>{name}</option>)}</select><input aria-label="Budget year" type="number" value={year} onChange={event=>setYear(Number(event.target.value))} className="w-24 rounded border border-slate-700 bg-slate-900 px-3 py-2"/></div></div>
    {summary.isLoading&&<p className="mt-6 text-slate-400">Loading budget summary...</p>}
    {summary.isError&&<p className="mt-6 text-red-400">Unable to load budgets.</p>}
    {summary.data&&<div className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-4"><article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><p className="text-sm text-slate-400">Total spending</p><p className="mt-2 text-xl font-semibold">{inr.format(Number(summary.data.totalSpending))}</p></article><article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><p className="text-sm text-slate-400">Overall budget</p><p className="mt-2 text-xl font-semibold">{inr.format(Number(summary.data.overallBudgetLimit))}</p></article><article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><p className="text-sm text-slate-400">Remaining</p><p className="mt-2 text-xl font-semibold">{inr.format(Number(summary.data.remainingOverallBudget))}</p></article><article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><p className="text-sm text-slate-400">Warnings / Exceeded</p><p className="mt-2 text-xl font-semibold">{summary.data.warningCount} / {summary.data.exceededCount}</p></article></div>}
    <div className="mt-6 grid gap-6 lg:grid-cols-[1fr_320px]"><div>{budgets.isLoading&&<p className="text-slate-400">Loading budget history...</p>}{budgets.data?.map(budget=><article key={budget.id} className="mb-3 rounded-xl border border-slate-800 bg-slate-900 p-4"><div className="flex items-start justify-between"><div><p className="font-semibold">{budget.categoryName||'Overall monthly budget'}</p><p className="mt-1 text-sm text-slate-400">{inr.format(Number(budget.actualSpending))} of {inr.format(Number(budget.amountLimit))}</p></div><span className={budget.status==='EXCEEDED'?'text-red-400':budget.status==='WARNING'?'text-amber-400':'text-emerald-400'}>{budget.status}</span></div><div className="mt-4 h-2 rounded bg-slate-800"><div className={budget.status==='EXCEEDED'?'h-2 rounded bg-red-500':budget.status==='WARNING'?'h-2 rounded bg-amber-500':'h-2 rounded bg-emerald-500'} style={{width:`${Math.min(Number(budget.utilizationPercentage),100)}%`}}/></div><div className="mt-2 flex justify-between text-sm text-slate-400"><span>{budget.utilizationPercentage}% utilized</span><span>{inr.format(Number(budget.remaining))} remaining</span></div><button className="mt-3 text-sm text-red-400" onClick={()=>{if(confirm('Delete this budget?'))remove.mutate(budget.id)}}>Delete</button></article>)}{budgets.data?.length===0&&!budgets.isLoading&&<p className="rounded border border-slate-800 p-6 text-slate-400">No budgets for this month.</p>}</div>
      <form className="h-fit rounded-xl border border-slate-800 bg-slate-900 p-4" onSubmit={form.handleSubmit(submit)}><h2 className="font-semibold">Create budget</h2><div className="mt-4 flex gap-2"><button type="button" onClick={()=>setKind('OVERALL')} className={kind==='OVERALL'?'rounded bg-emerald-500 px-3 py-2 text-slate-950':'rounded border border-slate-700 px-3 py-2'}>Overall</button><button type="button" onClick={()=>setKind('CATEGORY')} className={kind==='CATEGORY'?'rounded bg-emerald-500 px-3 py-2 text-slate-950':'rounded border border-slate-700 px-3 py-2'}>Category</button></div>
        {kind==='CATEGORY'&&<label className="mt-4 block text-sm">Category<select {...form.register('categoryId')} className="mt-1 w-full rounded border border-slate-700 bg-slate-950 p-2"><option value="">Select category</option>{categories.data?.filter(c=>c.active).map(c=><option value={c.id} key={c.id}>{c.name}</option>)}</select></label>}
        <label className="mt-4 block text-sm">Monthly limit<input {...form.register('amountLimit')} inputMode="decimal" className="mt-1 w-full rounded border border-slate-700 bg-slate-950 p-2"/>{form.formState.errors.amountLimit&&<span className="text-sm text-red-400">Enter a positive amount.</span>}</label>
        {save.isError&&<p className="mt-3 text-sm text-red-400">Unable to save budget.</p>}<button disabled={save.isPending} className="mt-4 w-full rounded bg-emerald-500 px-4 py-2 font-semibold text-slate-950">{save.isPending?'Saving...':'Create budget'}</button>
      </form></div>
  </section>
}
