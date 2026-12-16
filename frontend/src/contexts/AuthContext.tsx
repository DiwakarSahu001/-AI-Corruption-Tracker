import React, { createContext, useContext, useMemo, useState } from 'react'
import type { AuthUser, Role } from '@/types'
import * as authService from '@/services/authService'

interface AuthContextValue {
  user: AuthUser | null
  login: (email: string, password: string) => Promise<void>
  register: (payload: { email: string; password: string; firstName: string; lastName: string }) => Promise<void>
  logout: () => void
  hasRole: (...roles: Role[]) => boolean
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(() => authService.getStoredAuth())

  const value = useMemo<AuthContextValue>(() => ({
    user,
    async login(email, password) {
      const u = await authService.login(email, password)
      setUser(u)
    },
    async register(payload) {
      await authService.register(payload)
    },
    logout() {
      const stored = authService.getStoredAuth()
      void authService.logoutApi(stored?.refreshToken)
      setUser(null)
    },
    hasRole(...roles) {
      if (!user) return false
      return roles.includes(user.role)
    },
  }), [user])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
