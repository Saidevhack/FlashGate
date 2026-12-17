import axios from 'axios'
import type { AuthUser } from '../../../domain/auth/AuthUser'
import { apiClient } from './apiClient'

export interface AuthResponse {
  token: string
  user: AuthUser & { id: number }
}

async function postAuth(path: string, body: Record<string, string>): Promise<AuthResponse> {
  try {
    const { data } = await apiClient.post<AuthResponse>(path, body)
    return data
  } catch (err) {
    if (axios.isAxiosError(err)) {
      const msg = (err.response?.data as { message?: string } | undefined)?.message
      throw new Error(msg || err.message || 'Request failed')
    }
    throw err
  }
}

export const authApi = {
  login: (email: string, password: string) =>
    postAuth('/auth/login', { email, password }),
  signup: (name: string, email: string, password: string) =>
    postAuth('/auth/signup', { name, email, password }),
}
