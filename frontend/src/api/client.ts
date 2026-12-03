import axios from 'axios'
import type { AuthResponse } from '../types'

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'

export const api = axios.create({ baseURL })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export const authApi = {
  async login(email: string, password: string): Promise<AuthResponse> {
    const { data } = await api.post('/auth/login', { email, password })
    return data
  },
  async register(email: string, password: string, name: string): Promise<AuthResponse> {
    const { data } = await api.post('/auth/register', { email, password, name })
    return data
  },
}