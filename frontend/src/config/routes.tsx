import type { ReactNode } from 'react'
import { CheckoutPage } from '../adapters/in/ui/CheckoutPage'
import { DashboardPage } from '../adapters/in/ui/DashboardPage'
import { LoginPage } from '../adapters/in/ui/LoginPage'
import { ProtectedRoute } from '../adapters/in/ui/ProtectedRoute'
import { SeatMapPage } from '../adapters/in/ui/SeatMapPage'
import { SignupPage } from '../adapters/in/ui/SignupPage'
import { WaitingRoomPage } from '../adapters/in/ui/WaitingRoomPage'

export const ROUTES = {
  LOGIN: '/auth/login',
  SIGNUP: '/auth/signup',
  DASHBOARD: '/dashboard',
} as const

export function renderRoute(path: string, onNavigate: (next: string) => void): ReactNode {
  const checkoutMatch = path.match(/^\/checkout\/([^/]+)$/)
  if (checkoutMatch) {
    const holdId = checkoutMatch[1]
    return (
      <ProtectedRoute onNavigate={onNavigate}>
        <CheckoutPage holdId={holdId} onNavigate={onNavigate} />
      </ProtectedRoute>
    )
  }

  const seatsMatch = path.match(/^\/events\/(\d+)\/seats$/)
  if (seatsMatch) {
    const eventId = Number(seatsMatch[1])
    return (
      <ProtectedRoute onNavigate={onNavigate}>
        <SeatMapPage eventId={eventId} onNavigate={onNavigate} />
      </ProtectedRoute>
    )
  }

  const queueMatch = path.match(/^\/events\/(\d+)\/queue$/)
  if (queueMatch) {
    const eventId = Number(queueMatch[1])
    return (
      <ProtectedRoute onNavigate={onNavigate}>
        <WaitingRoomPage eventId={eventId} onNavigate={onNavigate} />
      </ProtectedRoute>
    )
  }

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
