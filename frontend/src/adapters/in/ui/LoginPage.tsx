import { useState } from 'react'
import { authApi } from '../../out/api/authApi'
import { useAuthStore } from '../../out/store/useAuthStore'
import { AuthFormField } from './AuthFormField'
import { AuthLayout } from './AuthLayout'
import { PasswordField } from './PasswordField'
import { useAccessibleForm } from './useAccessibleForm'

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
  selected: 'bg-seat-selected-bg border-seat-selected-border text-seat-selected-text',
  held: 'bg-seat-held-bg border-seat-held-border text-seat-held-text',
  booked: 'bg-seat-booked-bg border-seat-booked-border text-seat-booked-text',
} as const

const SEAT_LEGEND = [
  { label: 'Available', dot: 'bg-seat-available-border' },
  { label: 'Selected', dot: 'bg-seat-selected-bg' },
  { label: 'Held', dot: 'bg-seat-held-border' },
  { label: 'Booked', dot: 'bg-seat-booked-border' },
] as const

export function LoginPage({ onNavigate }: LoginPageProps) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [selectedSeats, setSelectedSeats] = useState<string[]>(['A3', 'B2'])
  const setAuth = useAuthStore((s) => s.setAuth)
  const { formRef, announcerRef } = useAccessibleForm()

  const toggleDemoSeat = (id: string) => {
    setSelectedSeats((prev) =>
      prev.includes(id) ? prev.filter((s) => s !== id) : [...prev, id],
    )
  }

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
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
      <div className="space-y-3">
        <h2 className="text-3xl font-bold tracking-[-0.02em] leading-tight">
          Atomic seat locking.
        </h2>
        <p className="text-sm text-border-strong leading-relaxed">
          Select your seats in real time with a guaranteed 10-minute hold window before checkout.
        </p>
      </div>

      <div className="rounded-md border border-secondary/40 bg-inverse p-5 space-y-4">
        <div className="flex items-center justify-between text-xs">
          <span className="text-border-strong font-medium">
            Interactive preview{' '}
            <span className="font-mono tabular-nums text-inverse-text">
              ({selectedSeats.length} selected)
            </span>
          </span>
          <span className="rounded-sm bg-brand-flash-bg px-2 py-0.5 font-mono font-bold tabular-nums text-brand-flash">
            08:45
          </span>
        </div>

        <div className="rounded-sm border border-secondary/30 bg-subtle/10 py-1 text-center text-xs font-medium text-border-strong">
          Stage
        </div>

        <div className="fg-stagger-pop grid grid-cols-4 gap-2">
          {DEMO_SEATS.map((seat) => {
            const isInteractive = seat.state === 'available' || seat.state === 'selected'
            const visualState = isInteractive
              ? selectedSeats.includes(seat.id)
                ? 'selected'
                : 'available'
              : seat.state

            return (
              <button
                key={seat.id}
                type="button"
                disabled={!isInteractive}
                aria-pressed={isInteractive ? selectedSeats.includes(seat.id) : undefined}
                aria-label={`Preview seat ${seat.id}, ${visualState}`}
                onClick={() => isInteractive && toggleDemoSeat(seat.id)}
                className={`fg-seat h-9 rounded-sm border-[1.5px] flex items-center justify-center font-mono text-xs font-semibold tabular-nums focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus ${
                  isInteractive ? 'cursor-pointer' : 'cursor-not-allowed'
                } ${SEAT_STYLES[visualState]}`}
              >
                {seat.id}
              </button>
            )
          })}
        </div>

        <div className="flex flex-wrap items-center gap-x-4 gap-y-1.5 pt-2 border-t border-secondary/30">
          {SEAT_LEGEND.map((item) => (
            <span key={item.label} className="inline-flex items-center gap-1.5 text-xs text-border-strong">
              <span className={`h-2 w-2 rounded-full ${item.dot}`} aria-hidden="true" />
              {item.label}
            </span>
          ))}
        </div>
      </div>
    </>
  )

  return (
    <AuthLayout
      headingId="login-heading"
      title="Log in"
      subtitle="Enter your email and password to access upcoming shows."
      sideContent={sideContent}
    >
      <form
        ref={formRef}
        method="POST"
        action="/auth/login"
        aria-labelledby="login-heading"
        onSubmit={handleSubmit}
        className="fg-stagger space-y-4"
      >
        {error && (
          <div
            role="alert"
            className="flex items-start gap-2 rounded-[6px] border border-status-error-border bg-status-error-bg px-3.5 py-2.5 text-sm text-status-error-text"
          >
            <svg
              width="16"
              height="16"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              aria-hidden="true"
              className="mt-0.5 shrink-0"
            >
              <circle cx="12" cy="12" r="10" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <span>{error}</span>
          </div>
        )}

        <AuthFormField
          id="login-email"
          name="email"
          type="email"
          label="Email"
          autoComplete="username"
          spellCheck={false}
          enterKeyHint="next"
          placeholder="you@example.com"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          errorMessage="Enter a valid email address in the format you@example.com."
        />

        <PasswordField
          id="login-password"
          name="password"
          label="Password"
          autoComplete="current-password"
          enterKeyHint="done"
          required
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          errorMessage="Enter your password."
        />

        <button
          type="submit"
          disabled={loading}
          className="fg-btn mt-2 min-h-[48px] w-full rounded-[6px] bg-inverse px-4 text-sm font-semibold text-inverse-text hover:opacity-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer disabled:opacity-60 disabled:cursor-not-allowed"
        >
          {loading ? 'Logging in...' : 'Log in'}
        </button>

        <div ref={announcerRef} aria-live="polite" className="visually-hidden" />
      </form>

      <p className="mt-6 text-center text-sm text-secondary">
        Don&apos;t have an account?{' '}
        <a
          href="/auth/signup"
          onClick={(e) => {
            e.preventDefault()
            onNavigate('/auth/signup')
          }}
          className="font-semibold text-brand-primary hover:text-brand-primary-hover underline underline-offset-2 focus-visible:outline-2 focus-visible:outline-border-focus rounded-[2px]"
        >
          Create account
        </a>
      </p>
    </AuthLayout>
  )
}
