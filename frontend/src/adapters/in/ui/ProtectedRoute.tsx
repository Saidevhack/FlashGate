import type { ReactNode } from 'react'
import { useAuthStore } from '../../out/store/useAuthStore'
import { LoginPage } from './LoginPage'

interface ProtectedRouteProps {
  onNavigate: (path: string) => void
  children: ReactNode
}

export function ProtectedRoute({ onNavigate, children }: ProtectedRouteProps) {
  const token = useAuthStore((s) => s.token)

  if (!token) {
    window.history.replaceState(null, '', '/auth/login')
    return <LoginPage onNavigate={onNavigate} />
  }

  return <>{children}</>
}
