import { useState } from 'react'
import { authApi } from '../../out/api/authApi'
import { useAuthStore } from '../../out/store/useAuthStore'
import { AuthFormField } from './AuthFormField'
import { AuthLayout } from './AuthLayout'
import { PasswordField } from './PasswordField'
import { useAccessibleForm } from './useAccessibleForm'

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
  const { formRef, announcerRef } = useAccessibleForm()

  const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      const res = await authApi.signup(name, email, password)
      setAuth(res.token, res.user)
      onNavigate('/dashboard')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Signup failed')
    } finally {
      setLoading(false)
    }
  }

  const sideContent = (
    <>
      <div className="space-y-3">
        <h2 className="text-3xl font-bold tracking-[-0.02em] leading-tight">
          Fair virtual waiting room.
        </h2>
        <p className="text-sm text-border-strong leading-relaxed">
          Join the FIFO queue, keep your spot across refreshes, and enter the seat map smoothly.
        </p>
      </div>

      <div className="rounded-md border border-secondary/40 bg-inverse p-5 space-y-4">
        <div className="flex items-center justify-between text-xs">
          <span className="text-border-strong font-medium">Queue position</span>
          <span className="inline-flex items-center gap-1.5 text-seat-available-border font-medium">
            <span className="h-2 w-2 rounded-full bg-seat-available-border" aria-hidden="true" />
            Active
          </span>
        </div>

        <div className="flex items-baseline justify-between">
          <span className="font-mono text-3xl font-bold tabular-nums text-inverse-text">
            #142
          </span>
          <span className="text-xs text-border-strong font-mono tabular-nums">
            ~2 min wait
          </span>
        </div>

        <div className="h-1.5 w-full rounded-full bg-secondary/30 overflow-hidden">
          <div className="fg-bar-fill h-full w-2/3 rounded-full bg-brand-primary" />
        </div>

        <p className="text-xs text-border-strong pt-2 border-t border-secondary/30">
          Your queue token stays synced if you reload this page.
        </p>
      </div>
    </>
  )

  return (
    <AuthLayout
      headingId="signup-heading"
      title="Create account"
      subtitle="Sign up to join flash sales and book event tickets."
      sideContent={sideContent}
    >
      <form
        ref={formRef}
        method="POST"
        action="/auth/signup"
        aria-labelledby="signup-heading"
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
          id="signup-name"
          name="name"
          type="text"
          label="Full name"
          autoComplete="name"
          enterKeyHint="next"
          placeholder="Alex Rivera"
          required
          value={name}
          onChange={(e) => setName(e.target.value)}
          errorMessage="Enter your full name."
        />

        <AuthFormField
          id="signup-email"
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
          id="signup-password"
          name="password"
          label="Password"
          hint="At least 8 characters."
          autoComplete="new-password"
          minLength={8}
          enterKeyHint="done"
          required
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          errorMessage="Use at least 8 characters for your password."
        />

        <button
          type="submit"
          disabled={loading}
          className="fg-btn mt-2 min-h-[48px] w-full rounded-[6px] bg-inverse px-4 text-sm font-semibold text-inverse-text hover:opacity-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer disabled:opacity-60 disabled:cursor-not-allowed"
        >
          {loading ? 'Creating account...' : 'Create account'}
        </button>

        <div ref={announcerRef} aria-live="polite" className="visually-hidden" />
      </form>

      <p className="mt-6 text-center text-sm text-secondary">
        Already have an account?{' '}
        <a
          href="/auth/login"
          onClick={(e) => {
            e.preventDefault()
            onNavigate('/auth/login')
          }}
          className="font-semibold text-brand-primary hover:text-brand-primary-hover underline underline-offset-2 focus-visible:outline-2 focus-visible:outline-border-focus rounded-[2px]"
        >
          Log in
        </a>
      </p>
    </AuthLayout>
  )
}
