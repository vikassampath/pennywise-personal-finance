import { zodResolver } from '@hookform/resolvers/zod'
import { useForm } from 'react-hook-form'
import { Link, useNavigate } from 'react-router-dom'
import { z } from 'zod'
import { useAuth } from '../context/AuthContext'
import type { RegisterInput } from '../types/auth'

const schema = z.object({ fullName: z.string().trim().min(2).max(200), email: z.string().email(), password: z.string().min(12) })
export function RegisterPage() {
  const { register: registerAccount } = useAuth()
  const navigate = useNavigate()
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<RegisterInput>({ resolver: zodResolver(schema) })
  return <section className="mx-auto max-w-md"><h1 className="text-2xl font-semibold">Create account</h1>
    <form className="mt-6 space-y-4" onSubmit={handleSubmit(async (input) => { await registerAccount(input); navigate('/') })}>
      <label className="block text-sm">Full name<input {...register('fullName')} className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2" />{errors.fullName && <span className="text-sm text-red-400">Enter your name.</span>}</label>
      <label className="block text-sm">Email<input {...register('email')} type="email" autoComplete="email" className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2" />{errors.email && <span className="text-sm text-red-400">Enter a valid email.</span>}</label>
      <label className="block text-sm">Password<input {...register('password')} type="password" autoComplete="new-password" className="mt-1 w-full rounded border border-slate-700 bg-slate-900 p-2" />{errors.password && <span className="text-sm text-red-400">Use at least 12 characters.</span>}</label>
      <button disabled={isSubmitting} className="w-full rounded bg-emerald-500 px-4 py-2 font-semibold text-slate-950">{isSubmitting ? 'Creating...' : 'Create account'}</button>
    </form><p className="mt-4 text-sm text-slate-400">Already registered? <Link className="text-emerald-400" to="/login">Sign in</Link></p>
  </section>
}
