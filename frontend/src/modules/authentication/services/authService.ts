import { apiClient } from '../../../lib/apiClient'
import type { AuthResponse, LoginInput, RegisterInput, User } from '../types/auth'

export async function initializeCsrf(): Promise<void> {
  await apiClient.get('/api/v1/auth/csrf')
}
export async function login(input: LoginInput): Promise<AuthResponse> {
  const { data } = await apiClient.post<AuthResponse>('/api/v1/auth/login', input)
  return data
}
export async function register(input: RegisterInput): Promise<AuthResponse> {
  const { data } = await apiClient.post<AuthResponse>('/api/v1/auth/register', input)
  return data
}
export async function currentUser(): Promise<User> {
  const { data } = await apiClient.get<User>('/api/v1/auth/me')
  return data
}
export async function logout(): Promise<void> {
  await apiClient.post('/api/v1/auth/logout')
}
