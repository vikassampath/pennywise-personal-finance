import { useState } from 'react'
import { RefreshCw, TrendingDown, TrendingUp, WalletCards } from 'lucide-react'
import { BarChart, Bar, CartesianGrid, Legend, PieChart, Pie, Cell, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { useQueryClient } from '@tanstack/react-query'
import { useDashboardSummary, useExpenseBreakdown, useMonthlyTrend, useRecentTransactions } from '../hooks/useDashboard'

const inr = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 })
const now = new Date()

export function DashboardPage() {
  const [year, setYear] = useState(now.getFullYear())
  const [month, setMonth] = useState(now.getMonth() + 1)
  const queryClient = useQueryClient()
  const summary = useDashboardSummary(year, month)
  const recent = useRecentTransactions(5)
  const trend = useMonthlyTrend(6)
  const breakdown = useExpenseBreakdown(year, month)
  const refresh = () => {
    void queryClient.invalidateQueries({ queryKey: ['dashboard'] })
    void queryClient.invalidateQueries({ queryKey: ['analytics'] })
  }
  const formatMoney = (value: string | number) => inr.format(Number(value))
  const months = ['January','February','March','April','May','June','July','August','September','October','November','December']
  const summaryCards = summary.data ? [
    { label: 'Monthly income', value: formatMoney(summary.data.totalIncome), icon: TrendingUp, tone: 'text-emerald-400' },
    { label: 'Monthly expenses', value: formatMoney(summary.data.totalExpenses), icon: TrendingDown, tone: 'text-amber-400' },
    { label: 'Net cash flow', value: formatMoney(summary.data.netCashFlow), icon: WalletCards, tone: 'text-sky-400' },
    { label: 'Savings rate', value: `${summary.data.savingsRate}%`, icon: TrendingUp, tone: 'text-violet-400' },
  ] : []
  const trendData = trend.data?.points.map(point => ({ name: `${point.month} ${point.year}`, Income: Number(point.income), Expenses: Number(point.expenses) })) ?? []
  const breakdownData = breakdown.data?.items.map(item => ({ name: item.categoryName, value: Number(item.amount), color: item.color })) ?? []

  return <section>
    <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
      <div><p className="text-sm text-slate-400">Personal finance overview</p><h1 className="text-2xl font-semibold">Welcome back</h1></div>
      <div className="flex flex-wrap items-center gap-2">
        <select aria-label="Month" value={month} onChange={event => setMonth(Number(event.target.value))} className="rounded-lg border border-slate-700 bg-slate-900 px-3 py-2">{months.map((name,index)=><option key={name} value={index+1}>{name}</option>)}</select>
        <input aria-label="Year" type="number" min="2000" max="2100" value={year} onChange={event => setYear(Number(event.target.value))} className="w-24 rounded-lg border border-slate-700 bg-slate-900 px-3 py-2"/>
        <button aria-label="Refresh dashboard" onClick={refresh} className="grid h-10 w-10 place-items-center rounded-lg border border-slate-700"><RefreshCw size={17}/></button>
      </div>
    </div>
    {summary.isLoading||trend.isLoading||breakdown.isLoading||recent.isLoading ? <p className="mt-8 text-slate-400" role="status">Loading dashboard...</p> : null}
    {summary.isError||trend.isError||breakdown.isError||recent.isError ? <p className="mt-8 rounded-lg border border-red-900 bg-red-950 p-4 text-red-300">Unable to load dashboard data. Please try again.</p> : null}
    {summary.data && <div className="mt-6 grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
      {summaryCards.map(({label,value,icon:Icon,tone})=> <article key={label} className="rounded-xl border border-slate-800 bg-slate-900 p-5"><div className="flex items-center justify-between"><p className="text-sm text-slate-400">{label}</p><Icon size={18} className={tone}/></div><p className="mt-3 text-xl font-semibold">{value}</p></article>)}
      <article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><p className="text-sm text-slate-400">Net balance from recorded transactions</p><p className="mt-3 text-xl font-semibold">{formatMoney(summary.data.recordedNetBalance)}</p></article>
    </div>}
    <div className="mt-6 grid gap-6 xl:grid-cols-[1.6fr_1fr]">
      <article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><h2 className="font-semibold">Income versus expenses</h2>{trendData.length===0?<p className="mt-6 text-slate-400">No chart data.</p>:<div className="mt-4 h-72"><ResponsiveContainer width="100%" height="100%"><BarChart data={trendData}><CartesianGrid stroke="#334155" strokeDasharray="3 3"/><XAxis dataKey="name" stroke="#94a3b8"/><YAxis stroke="#94a3b8"/><Tooltip/><Legend/><Bar dataKey="Income" fill="#10b981"/><Bar dataKey="Expenses" fill="#f59e0b"/></BarChart></ResponsiveContainer></div>}</article>
      <article className="rounded-xl border border-slate-800 bg-slate-900 p-5"><h2 className="font-semibold">Expense breakdown</h2>{breakdownData.length===0?<p className="mt-6 text-slate-400">No expense data for this period.</p>:<div className="mt-4 h-72"><ResponsiveContainer width="100%" height="100%"><PieChart><Pie data={breakdownData} dataKey="value" nameKey="name" innerRadius={58} outerRadius={92}>{breakdownData.map(item=><Cell key={item.name} fill={item.color}/>)}</Pie><Tooltip/></PieChart></ResponsiveContainer></div>}</article>
    </div>
    <article className="mt-6 rounded-xl border border-slate-800 bg-slate-900 p-5"><div className="flex items-center justify-between"><h2 className="font-semibold">Recent transactions</h2><span className="text-sm text-slate-400">{summary.data?.transactionCount ?? 0} in selected month</span></div>{recent.data?.length?<div className="mt-4 divide-y divide-slate-800">{recent.data.map(transaction=><div key={transaction.id} className="flex items-center justify-between py-3"><div><p className="font-medium">{transaction.description}</p><p className="text-sm text-slate-400">{transaction.categoryName} · {transaction.transactionDate}</p></div><span className={transaction.type==='INCOME'?'font-semibold text-emerald-400':'font-semibold text-amber-400'}>{transaction.type==='INCOME'?'+':'−'}{formatMoney(transaction.amount)}</span></div>)}</div>:<p className="mt-4 text-slate-400">No recent transactions.</p>}</article>
  </section>
}
