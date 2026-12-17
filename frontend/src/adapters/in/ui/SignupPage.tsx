import { useState } from 'react'
import { authApi } from '../../out/api/authApi'
import { useAuthStore } from '../../out/store/useAuthStore'
import { AuthLayout } from './AuthLayout'

interface SignupPageProps {
  onNavigate: (path: string) => void
}

export function SignupPage({ onNavigate }: SignupPageProps) {
  const [name, setName] = useState('')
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
      const res = await authApi.signup(name, email, password)
      setAuth(res.token, res.user)
      onNavigate('/auth/login')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Signup failed')
    } finally {
      setLoading(false)
    }
  }

  const sideContent = (
    <>
      <div className="space-y-2">
        <h2 className="text-3xl font-bold tracking-[-0.02em] leading-tight">
          Fair virtual waiting room.
        </h2>
        <p className="text-sm text-border-strong leading-relaxed">
          Join the FIFO queue, keep your spot across refreshes, and enter smoothly.
        </p>
      </div>

      <div className="rounded-md border border-secondary/40 bg-surface/5 p-5 space-y-3">
        <div className="flex items-center justify-between text-xs">
          <span className="text-border-strong font-medium">Queue position</span>
          <span className="flex items-center gap-1.5 text-seat-available-border font-medium">
            <span className="h-2 w-2 rounded-full bg-seat-available-border animate-ping" />
            Live
          </span>
        </div>

        <div className="flex items-baseline justify-between">
          <span className="font-mono text-2xl font-bold tabular-nums text-inverse-text">
            #142
          </span>
          <span className="text-xs text-border-strong">Estimated wait: ~2 min</span>
        </div>

        <div className="h-1.5 w-full rounded-full bg-secondary/30 overflow-hidden">
          <div className="h-full w-2/3 rounded-full bg-brand-primary animate-pulse" />
        </div>
      </div>
    </>
  )

  return (
    <AuthLayout title="Create account" subtitle="Sign up to book event tickets" sideContent={sideContent}>
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="rounded-[6px] border border-status-error-border bg-status-error-bg px-3 py-2 text-sm text-status-error-text">
            {error}
          </div>
        )}
        <div>
          <label htmlFor="signup-name" className="block text-sm font-medium text-primary mb-1">
            Name
          </label>
          <input
            id="signup-name"
            type="text"
            required
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="w-full rounded-[6px] border border-border-default bg-surface px-3 py-2 text-sm text-primary focus:outline-2 focus:outline-border-focus"
          />
        </div>

        <div>
          <label htmlFor="signup-email" className="block text-sm font-medium text-primary mb-1">
            Email
          </label>
          <input
            id="signup-email"
            type="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full rounded-[6px] border border-border-default bg-surface px-3 py-2 text-sm text-primary focus:outline-2 focus:outline-border-focus"
          />
        </div>

        <div>
          <label htmlFor="signup-password" className="block text-sm font-medium text-primary mb-1">
            Password
          </label>
          <input
            id="signup-password"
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
          {loading ? 'Signing up...' : 'Sign up'}
        </button>
      </form>

      <p className="mt-5 text-center text-sm text-secondary">
        Already have an account?{' '}
        <a
          href="/auth/login"
          onClick={(e) => {
            e.preventDefault()
            onNavigate('/auth/login')
          }}
          className="font-medium text-brand-primary hover:text-brand-primary-hover underline"
        >
          Log in
        </a>
      </p>
    </AuthLayout>
  )
}
