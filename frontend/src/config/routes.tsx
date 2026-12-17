import type { ReactNode } from 'react'
import { DashboardPage } from '../adapters/in/ui/DashboardPage'
import { LoginPage } from '../adapters/in/ui/LoginPage'
import { ProtectedRoute } from '../adapters/in/ui/ProtectedRoute'
import { SignupPage } from '../adapters/in/ui/SignupPage'

export const ROUTES = {
  LOGIN: '/auth/login',
  SIGNUP: '/auth/signup',
  DASHBOARD: '/dashboard',
} as const

export function renderRoute(path: string, onNavigate: (next: string) => void): ReactNode {
  switch (path) {
    case ROUTES.SIGNUP:
      return <SignupPage onNavigate={onNavigate} />
    case ROUTES.DASHBOARD:
      return (
        <ProtectedRoute onNavigate={onNavigate}>
          <DashboardPage onNavigate={onNavigate} />
        </ProtectedRoute>
      )
    case ROUTES.LOGIN:
    default:
      return <LoginPage onNavigate={onNavigate} />
  }
}
