import type { AxiosInstance } from 'axios'

export type User = { id: string; email: string; fullName: string | null }
export type AuthResponse = { accessToken: string; expiresIn: number; user: User }
export type LoginInput = { email: string; password: string }
export type RegisterInput = LoginInput & { fullName: string }
export type AuthContextValue = {
  user: User | null
  isLoading: boolean
  login: (input: LoginInput) => Promise<void>
  register: (input: RegisterInput) => Promise<void>
  logout: () => Promise<void>
}
export type AuthClient = AxiosInstance
