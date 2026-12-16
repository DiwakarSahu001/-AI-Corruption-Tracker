import { api } from '@/api/client'
import type { AuthUser, Role } from '@/types'

interface BackendAuthResponse {
  accessToken: string
  refreshToken?: string
  tokenType?: string
  expiresIn?: number
  user?: {
    id: string
    firstName?: string
    lastName?: string
    email: string
    role: Role
  }
}

function toAuthUser(data: BackendAuthResponse, fallbackEmail?: string): AuthUser {
  return {
    userId: data.user?.id || '',
    email: data.user?.email || fallbackEmail || '',
    role: (data.user?.role || 'CITIZEN') as Role,
    accessToken: data.accessToken,
    refreshToken: data.refreshToken,
  }
}

export async function login(email: string, password: string): Promise<AuthUser> {
  const { data } = await api.post<BackendAuthResponse>('/api/auth/login', { email, password })
  if (!data?.accessToken) {
    throw new Error('Invalid login response: missing accessToken')
  }
  const user = toAuthUser(data, email)
  localStorage.setItem('ct_auth', JSON.stringify(user))
  return user
}

export async function register(payload: {
  email: string
  password: string
  firstName: string
  lastName: string
}): Promise<void> {
  await api.post('/api/auth/register', {
    email: payload.email,
    password: payload.password,
    firstName: payload.firstName,
    lastName: payload.lastName,
  })
}

export async function refresh(refreshToken: string): Promise<AuthUser> {
  const { data } = await api.post<BackendAuthResponse>('/api/auth/refresh', { refreshToken })
  const user = toAuthUser(data)
  localStorage.setItem('ct_auth', JSON.stringify(user))
  return user
}

export async function logoutApi(refreshToken?: string): Promise<void> {
  try {
    if (refreshToken) {
      await api.post('/api/auth/logout', { refreshToken })
    }
  } catch {
    // ignore network errors on logout
  }
  localStorage.removeItem('ct_auth')
}

export function logout() {
  localStorage.removeItem('ct_auth')
}

export function getStoredAuth(): AuthUser | null {
  const raw = localStorage.getItem('ct_auth')
  if (!raw) return null
  try {
    return JSON.parse(raw) as AuthUser
  } catch {
    return null
  }
}
