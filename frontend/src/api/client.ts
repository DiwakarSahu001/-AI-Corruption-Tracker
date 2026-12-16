import axios from 'axios'
import toast from 'react-hot-toast'

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

export const api = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
})

api.interceptors.request.use((config) => {
  const raw = localStorage.getItem('ct_auth')
  if (raw) {
    try {
      const auth = JSON.parse(raw)
      if (auth.accessToken) {
        config.headers.Authorization = `Bearer ${auth.accessToken}`
      }
    } catch { /* ignore */ }
  }
  return config
})

api.interceptors.response.use(
  (r) => r,
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || 'Request failed'
    if (status === 401) {
      localStorage.removeItem('ct_auth')
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login'
      }
    }
    if (status && status >= 400 && status !== 401) {
      toast.error(message)
    }
    return Promise.reject(error)
  }
)
