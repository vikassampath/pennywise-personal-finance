import { apiClient } from '../../../lib/apiClient'

export interface HealthResponse {
  status: 'UP' | 'DOWN'
  service: string
}

export async function getApiHealth(): Promise<HealthResponse> {
  const response = await apiClient.get<HealthResponse>('/api/v1/health')
  return response.data
}
