import { createContext, useContext, useEffect, useMemo, useState, type PropsWithChildren } from 'react'
import { setAccessToken } from '../../../lib/apiClient'
import { currentUser, initializeCsrf, login as loginRequest, logout as logoutRequest, register as registerRequest } from '../services/authService'
import type { AuthContextValue, LoginInput, RegisterInput, User } from '../types/auth'

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: PropsWithChildren) {
  const [user, setUser] = useState<User | null>(null)
  const [isLoading, setLoading] = useState(true)
  useEffect(() => {
    initializeCsrf().catch(() => undefined)
    currentUser().then(setUser).catch(() => setUser(null)).finally(() => setLoading(false))
  }, [])
  const value = useMemo<AuthContextValue>(() => ({
    user,
    isLoading,
    async login(input: LoginInput) {
      const response = await loginRequest(input)
      setAccessToken(response.accessToken)
      setUser(response.user)
    },
    async register(input: RegisterInput) {
      const response = await registerRequest(input)
      setAccessToken(response.accessToken)
      setUser(response.user)
    },
    async logout() {
      await logoutRequest()
      setAccessToken(null)
      setUser(null)
    },
  }), [isLoading, user])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
