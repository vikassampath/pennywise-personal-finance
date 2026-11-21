import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export function ProtectedRoute() {
  const { user, isLoading } = useAuth()
  const location = useLocation()
  if (isLoading) return <p className="p-8 text-slate-400">Loading session...</p>
  return user ? <Outlet /> : <Navigate to="/login" replace state={{ from: location.pathname }} />
}
