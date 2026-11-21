import axios from 'axios'

let accessToken: string | null = null
let refreshRequest: Promise<string | null> | null = null

export const apiClient = axios.create({
  baseURL: '/',
  withCredentials: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
  headers: {
    Accept: 'application/json',
  },
})

export function setAccessToken(token: string | null) {
  accessToken = token
}

apiClient.interceptors.request.use((config) => {
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
  return config
})

apiClient.interceptors.response.use(undefined, async (error) => {
  const original = error.config
  const isAuthOperation = ['/auth/login', '/auth/register', '/auth/refresh', '/auth/csrf']
    .some((path) => original?.url?.includes(path))
  if (error.response?.status !== 401 || original?._retry || isAuthOperation) throw error
  original._retry = true
  refreshRequest ??= apiClient.post<{ accessToken: string }>('/api/v1/auth/refresh')
    .then(({ data }) => { setAccessToken(data.accessToken); return data.accessToken })
    .catch(() => { setAccessToken(null); return null })
    .finally(() => { refreshRequest = null })
  const token = await refreshRequest
  if (!token) throw error
  original.headers.Authorization = `Bearer ${token}`
  return apiClient(original)
})
