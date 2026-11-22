import { BrowserRouter, NavLink, Outlet, Route, Routes } from 'react-router-dom'
import { BarChart3, Bell, LayoutDashboard, LogOut, PiggyBank, Settings, Tags, WalletCards } from 'lucide-react'
import { AnalyticsPage } from './modules/analytics/pages/AnalyticsPage'
import { BudgetsPage } from './modules/budgets/pages/BudgetsPage'
import { DashboardPage } from './modules/dashboard/pages/DashboardPage'
import { LoginPage } from './modules/authentication/pages/LoginPage'
import { RegisterPage } from './modules/authentication/pages/RegisterPage'
import { ProtectedRoute } from './modules/authentication/components/ProtectedRoute'
import { useAuth } from './modules/authentication/context/AuthContext'
import { SettingsPage } from './modules/settings/pages/SettingsPage'
import { TransactionsPage } from './modules/transactions/pages/TransactionsPage'
import { CategoriesPage } from './modules/categories/pages/CategoriesPage'
import { BudgetAlertsPage } from './modules/notification/pages/BudgetAlertsPage'
import { useBudgetAlerts } from './modules/notification/hooks/useBudgetAlerts'
import { ReportsPage } from './modules/reports/pages/ReportsPage'
import { SavingsGoalsPage } from './modules/savings/pages/SavingsGoalsPage'
import { RecurringTransactionsPage } from './modules/recurring/pages/RecurringTransactionsPage'

const navigation = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/transactions', label: 'Transactions', icon: WalletCards },
  { to: '/categories', label: 'Categories', icon: Tags },
  { to: '/budgets', label: 'Budgets', icon: PiggyBank },
  { to: '/savings-goals', label: 'Savings goals', icon: PiggyBank },
  { to: '/recurring-transactions', label: 'Recurring', icon: WalletCards },
  { to: '/analytics', label: 'Analytics', icon: BarChart3 },
  { to: '/reports', label: 'Reports', icon: WalletCards },
  { to: '/settings', label: 'Settings', icon: Settings },
]

function Shell() {
  const { user, logout } = useAuth()
  const unread=useBudgetAlerts(true)
  return <div className="min-h-screen bg-slate-950 text-slate-100 md:flex">
    <aside className="border-b border-slate-800 bg-slate-900 px-4 py-4 md:w-64 md:border-b-0 md:border-r">
      <NavLink to="/" className="mb-6 flex items-center gap-2 text-lg font-semibold"><span className="grid h-9 w-9 place-items-center rounded-lg bg-emerald-500 text-slate-950">SP</span>Secure Finance</NavLink>
      <nav className="flex gap-2 overflow-x-auto md:flex-col">{navigation.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} end={to === '/'} className={({ isActive }) => `flex shrink-0 items-center gap-3 rounded-lg px-3 py-2 text-sm ${isActive ? 'bg-emerald-500 text-slate-950' : 'text-slate-300 hover:bg-slate-800'}`}><Icon size={18} />{label}</NavLink>)}</nav>
    </aside>
    <main className="min-w-0 flex-1"><header className="flex h-16 items-center justify-between border-b border-slate-800 px-5 md:px-8"><span className="text-sm text-slate-400">Asia/Kolkata · INR</span><div className="flex items-center gap-3 text-sm text-slate-300"><NavLink to="/alerts" aria-label="Budget alerts" className="relative"><Bell size={18}/>{(unread.data?.totalElements||0)>0&&<span className="absolute -right-2 -top-2 grid h-4 min-w-4 place-items-center rounded-full bg-red-500 px-1 text-[10px] text-white">{unread.data?.totalElements}</span>}</NavLink><span>{user?.email}</span><button aria-label="Sign out" onClick={() => void logout()}><LogOut size={18} /></button></div></header><div className="p-5 md:p-8"><Outlet /></div></main>
  </div>
}

export default function App() {
  return <BrowserRouter><Routes><Route path="/login" element={<LoginPage />} /><Route path="/register" element={<RegisterPage />} /><Route element={<ProtectedRoute />}><Route element={<Shell />}><Route path="/" element={<DashboardPage />} /><Route path="/transactions" element={<TransactionsPage />} /><Route path="/categories" element={<CategoriesPage />} /><Route path="/budgets" element={<BudgetsPage />} /><Route path="/savings-goals" element={<SavingsGoalsPage />} /><Route path="/recurring-transactions" element={<RecurringTransactionsPage />} /><Route path="/alerts" element={<BudgetAlertsPage />} /><Route path="/analytics" element={<AnalyticsPage />} /><Route path="/reports" element={<ReportsPage />} /><Route path="/settings" element={<SettingsPage />} /></Route></Route></Routes></BrowserRouter>
}
