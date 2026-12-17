import { useState } from 'react'
import { authApi } from '../../out/api/authApi'
import { useAuthStore } from '../../out/store/useAuthStore'
import { AuthLayout } from './AuthLayout'

interface LoginPageProps {
  onNavigate: (path: string) => void
}

const DEMO_SEATS = [
  { id: 'A1', state: 'booked' },
  { id: 'A2', state: 'available' },
  { id: 'A3', state: 'selected' },
  { id: 'A4', state: 'held' },
  { id: 'B1', state: 'available' },
  { id: 'B2', state: 'selected' },
  { id: 'B3', state: 'available' },
  { id: 'B4', state: 'booked' },
] as const

const SEAT_STYLES = {
  available: 'bg-seat-available-bg border-seat-available-border text-seat-available-text',
  selected: 'bg-seat-selected-bg border-seat-selected-border text-seat-selected-text animate-pulse',
  held: 'bg-seat-held-bg border-seat-held-border text-seat-held-text',
  booked: 'bg-seat-booked-bg border-seat-booked-border text-seat-booked-text',
} as const

export function LoginPage({ onNavigate }: LoginPageProps) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const setAuth = useAuthStore((s) => s.setAuth)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      const res = await authApi.login(email, password)
      setAuth(res.token, res.user)
      onNavigate('/dashboard')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Login failed')
    } finally {
      setLoading(false)
    }
  }

  const sideContent = (
    <>
      <div className="space-y-2">
        <h2 className="text-3xl font-bold tracking-[-0.02em] leading-tight">
          Atomic seat locking.
        </h2>
        <p className="text-sm text-border-strong leading-relaxed">
          Pick your seats in real time with a guaranteed 10-minute hold window.
        </p>
      </div>

      <div className="rounded-md border border-secondary/40 bg-surface/5 p-5 space-y-4">
        <div className="flex items-center justify-between text-xs">
          <span className="text-border-strong font-medium">Live seat map</span>
          <span className="rounded-sm bg-brand-flash-bg px-2 py-0.5 font-mono font-bold tabular-nums text-brand-flash">
            08:45
          </span>
        </div>

        <div className="grid grid-cols-4 gap-2">
          {DEMO_SEATS.map((seat) => (
            <div
              key={seat.id}
              className={`h-8 rounded-sm border-[1.5px] flex items-center justify-center font-mono text-xs font-semibold ${SEAT_STYLES[seat.state]}`}
            >
              {seat.id}
            </div>
          ))}
        </div>
      </div>
    </>
  )

  return (
    <AuthLayout title="Log in" subtitle="Enter your credentials to continue" sideContent={sideContent}>
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="rounded-[6px] border border-status-error-border bg-status-error-bg px-3 py-2 text-sm text-status-error-text">
            {error}
          </div>
        )}
        <div>
          <label htmlFor="login-email" className="block text-sm font-medium text-primary mb-1">
            Email
          </label>
          <input
            id="login-email"
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full rounded-[6px] border border-border-default bg-surface px-3 py-2 text-sm text-primary focus:outline-2 focus:outline-border-focus"
          />
        </div>

        <div>
          <label htmlFor="login-password" className="block text-sm font-medium text-primary mb-1">
            Password
          </label>
          <input
            id="login-password"
            type="password"
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            className="w-full rounded-[6px] border border-border-default bg-surface px-3 py-2 text-sm text-primary focus:outline-2 focus:outline-border-focus"
          />
        </div>

        <button
          type="submit"
          disabled={loading}
          className="w-full h-[42px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text cursor-pointer disabled:opacity-60"
        >
          {loading ? 'Logging in...' : 'Log in'}
        </button>
      </form>

      <p className="mt-5 text-center text-sm text-secondary">
        Don&apos;t have an account?{' '}
        <a
          href="/auth/signup"
          onClick={(e) => {
            e.preventDefault()
            onNavigate('/auth/signup')
          }}
          className="font-medium text-brand-primary hover:text-brand-primary-hover underline"
        >
          Sign up
        </a>
      </p>
    </AuthLayout>
  )
}
