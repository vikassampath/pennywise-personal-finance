import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useCategories } from '../../categories/hooks/useCategories'
import { useCreateTransaction, useDeleteTransaction, useTransactions, useUpdateTransaction } from '../hooks/useTransactions'
import type { Transaction, TransactionInput, TransactionType } from '../types/transaction'

const schema=z.object({type:z.enum(['INCOME','EXPENSE']),amount:z.string().regex(/^(?:0*[1-9]\d*)(?:\.\d{1,2})?$|^0*\d+\.\d{1,2}$/),categoryId:z.string().uuid(),description:z.string().trim().min(1).max(500),notes:z.string().max(5000).optional(),transactionDate:z.string().min(10)})
const inr=new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR'})
export function TransactionsPage() {
  const [type,setType]=useState<TransactionType>('EXPENSE')
  const [page,setPage]=useState(0)
  const [search,setSearch]=useState('')
  const [categoryId,setCategoryId]=useState('')
  const [fromDate,setFromDate]=useState('')
  const [toDate,setToDate]=useState('')
  const [editing,setEditing]=useState<Transaction|null>(null)
  const categories=useCategories(type)
  const transactions=useTransactions({page,size:20,transactionType:type,categoryId:categoryId||undefined,search:search||undefined,fromDate:fromDate||undefined,toDate:toDate||undefined})
  const create=useCreateTransaction(); const update=useUpdateTransaction(); const remove=useDeleteTransaction()
  const form=useForm<TransactionInput>({resolver:zodResolver(schema),defaultValues:{type:'EXPENSE',amount:'',categoryId:'',description:'',notes:'',transactionDate:new Date().toISOString().slice(0,10)}})
  function submit(input:TransactionInput){if(editing) update.mutate({id:editing.id,input},{onSuccess:()=>setEditing(null)});else create.mutate(input)}
  function edit(transaction:Transaction){setEditing(transaction);setType(transaction.type);form.reset({type:transaction.type,amount:transaction.amount,categoryId:transaction.categoryId,description:transaction.description,notes:transaction.notes||'',transactionDate:transaction.transactionDate})}
  return <section><div className="flex items-center justify-between"><h1 className="text-2xl font-semibold">Transactions</h1><button className="rounded bg-emerald-500 px-4 py-2 font-semibold text-slate-950" onClick={()=>{setEditing(null);form.reset({type,amount:'',categoryId:'',description:'',notes:'',transactionDate:new Date().toISOString().slice(0,10)})}}>Add transaction</button></div>
    <div className="mt-5 grid gap-3 rounded-lg border border-slate-800 p-4 md:grid-cols-5"><input value={search} onChange={event=>setSearch(event.target.value)} placeholder="Search" className="rounded border border-slate-700 bg-slate-900 px-3 py-2"/><select value={type} onChange={event=>setType(event.target.value as TransactionType)} className="rounded border border-slate-700 bg-slate-900 px-3 py-2"><option>EXPENSE</option><option>INCOME</option></select><select value={categoryId} onChange={event=>setCategoryId(event.target.value)} className="rounded border border-slate-700 bg-slate-900 px-3 py-2"><option value="">All categories</option>{categories.data?.map(category=><option key={category.id} value={category.id}>{category.name}</option>)}</select><input type="date" value={fromDate} onChange={event=>setFromDate(event.target.value)} className="rounded border border-slate-700 bg-slate-900 px-3 py-2"/><input type="date" value={toDate} onChange={event=>setToDate(event.target.value)} className="rounded border border-slate-700 bg-slate-900 px-3 py-2"/></div>
    {transactions.isLoading&&<p className="mt-6 text-slate-400">Loading transactions...</p>}
    {transactions.isError&&<p className="mt-6 text-red-400">Unable to load transactions.</p>}
    {transactions.data&&transactions.data.content.length===0&&!transactions.isLoading&&<p className="mt-6 rounded border border-slate-800 p-6 text-slate-400">No transactions found.</p>}
    {transactions.data&&transactions.data.content.length>0&&<div className="mt-5 overflow-x-auto"><table className="w-full text-left"><thead><tr className="border-b border-slate-800 text-sm text-slate-400"><th className="p-3">Date</th><th>Category</th><th>Description</th><th>Type</th><th className="text-right">Amount</th><th /></tr></thead><tbody>{transactions.data.content.map(transaction=><tr key={transaction.id} className="border-b border-slate-800"><td className="p-3">{transaction.transactionDate}</td><td>{transaction.categoryName}</td><td>{transaction.description}</td><td><span className={transaction.type==='INCOME'?'text-emerald-400':'text-amber-400'}>{transaction.type}</span></td><td className="text-right font-semibold">{inr.format(Number(transaction.amount))}</td><td className="p-3 text-right"><button className="mr-3 text-sm" onClick={()=>edit(transaction)}>Edit</button><button className="text-sm text-red-400" onClick={()=>{if(confirm('Delete this transaction?')) remove.mutate(transaction.id)}}>Delete</button></td></tr>)}</tbody></table></div>}
    {transactions.data&&transactions.data.totalPages>1&&<div className="mt-4 flex justify-between"><button disabled={page===0} onClick={()=>setPage(page-1)}>Previous</button><span>Page {page+1} of {transactions.data.totalPages}</span><button disabled={page>=transactions.data.totalPages-1} onClick={()=>setPage(page+1)}>Next</button></div>}
    <form className="mt-6 grid gap-3 rounded-lg border border-slate-800 p-4 md:grid-cols-2" onSubmit={form.handleSubmit(submit)}><h2 className="md:col-span-2 text-lg font-semibold">{editing?'Edit transaction':'Add transaction'}</h2>
      <label>Type<select {...form.register('type')} onChange={event=>{form.setValue('type',event.target.value as TransactionType);setType(event.target.value as TransactionType);form.setValue('categoryId','')}} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"><option value="EXPENSE">Expense</option><option value="INCOME">Income</option></select></label>
      <label>Amount<input {...form.register('amount')} inputMode="decimal" className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"/>{form.formState.errors.amount&&<span className="text-sm text-red-400">Enter a positive amount.</span>}</label>
      <label>Category<select {...form.register('categoryId')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"><option value="">Select category</option>{categories.data?.filter(category=>category.active).map(category=><option key={category.id} value={category.id}>{category.name}</option>)}</select>{form.formState.errors.categoryId&&<span className="text-sm text-red-400">Select a category.</span>}</label>
      <label>Date<input type="date" {...form.register('transactionDate')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"/></label>
      <label className="md:col-span-2">Description<input {...form.register('description')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"/>{form.formState.errors.description&&<span className="text-sm text-red-400">Enter a description.</span>}</label>
      <label className="md:col-span-2">Notes<textarea {...form.register('notes')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"/></label>
      {(create.isError||update.isError)&&<p className="text-sm text-red-400 md:col-span-2">Unable to save transaction. Check category and amount.</p>}
      <button disabled={create.isPending||update.isPending} className="rounded bg-emerald-500 px-4 py-2 font-semibold text-slate-950 md:col-span-2">{editing?'Save changes':'Create transaction'}</button>
    </form>
  </section>
}
