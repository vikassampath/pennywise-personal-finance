import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useCategories, useCreateCategory, useDeactivateCategory } from '../hooks/useCategories'
import type { CategoryType, CreateCategoryInput } from '../types/category'

const schema=z.object({ name:z.string().trim().min(1).max(100), type:z.enum(['INCOME','EXPENSE']), color:z.string().regex(/^#[0-9A-Fa-f]{6}$/), icon:z.string().max(50) })
export function CategoriesPage() {
  const [type,setType]=useState<CategoryType>('EXPENSE')
  const categories=useCategories(type)
  const create=useCreateCategory()
  const deactivate=useDeactivateCategory()
  const form=useForm<CreateCategoryInput>({resolver:zodResolver(schema),defaultValues:{name:'',type:'EXPENSE',color:'#64748B',icon:'circle'}})
  return <section><div className="flex items-center justify-between"><h1 className="text-2xl font-semibold">Categories</h1><div className="flex gap-2"><button className={type==='INCOME'?'rounded bg-emerald-500 px-3 py-2 text-slate-950':'rounded border border-slate-700 px-3 py-2'} onClick={()=>setType('INCOME')}>Income</button><button className={type==='EXPENSE'?'rounded bg-emerald-500 px-3 py-2 text-slate-950':'rounded border border-slate-700 px-3 py-2'} onClick={()=>setType('EXPENSE')}>Expense</button></div></div>
    {categories.isLoading&&<p className="mt-6 text-slate-400">Loading categories...</p>}
    {categories.isError&&<p className="mt-6 text-red-400">Unable to load categories.</p>}
    <div className="mt-6 grid gap-4 md:grid-cols-[1fr_320px]"><div className="grid gap-3 sm:grid-cols-2">{categories.data?.map(category=><article key={category.id} className="rounded-lg border border-slate-800 p-4"><div className="flex items-center justify-between"><div><span className="mr-2 inline-block h-3 w-3 rounded-full" style={{backgroundColor:category.color}}/><strong>{category.name}</strong></div><button aria-label={`Deactivate ${category.name}`} className="text-sm text-red-400" onClick={()=>{if(confirm(`Deactivate ${category.name}?`)) deactivate.mutate(category.id)}}>Deactivate</button></div><p className="mt-2 text-sm text-slate-400">{category.type} · {category.active?'Active':'Inactive'}</p></article>)}</div>
      <form className="h-fit rounded-lg border border-slate-800 p-4" onSubmit={form.handleSubmit(input=>create.mutateAsync({...input,type}).then(()=>form.reset({name:'',type,color:'#64748B',icon:'circle'})))}>
        <h2 className="font-semibold">Create category</h2><label className="mt-4 block text-sm">Name<input {...form.register('name')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"/></label>
        {form.formState.errors.name&&<p className="text-sm text-red-400">Enter a valid name.</p>}
        <label className="mt-3 block text-sm">Color<input type="color" {...form.register('color')} className="mt-1 h-10 w-full rounded border border-slate-700 bg-slate-900"/></label>
        <label className="mt-3 block text-sm">Icon<input {...form.register('icon')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2"/></label>
        {create.isError&&<p className="mt-3 text-sm text-red-400">Unable to save category.</p>}
        <button disabled={create.isPending} className="mt-4 w-full rounded bg-emerald-500 px-4 py-2 font-semibold text-slate-950">{create.isPending?'Saving...':'Create'}</button>
      </form></div>
  </section>
}
