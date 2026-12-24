import type { InputHTMLAttributes } from 'react'

interface AuthFormFieldProps
  extends Omit<InputHTMLAttributes<HTMLInputElement>, 'id' | 'className'> {
  id: string
  label: string
  hint?: string
  errorMessage: string
}

export function AuthFormField({
  id,
  label,
  hint,
  errorMessage,
  ...inputProps
}: AuthFormFieldProps) {
  const hintId = hint ? `${id}-hint` : undefined
  const errorId = `${id}-error`

  return (
    <div className="auth-field flex flex-col gap-1">
      <label htmlFor={id} className="text-sm font-medium text-primary">
        {label}
      </label>

      {hint && (
        <span id={hintId} className="auth-hint text-xs text-muted">
          {hint}
        </span>
      )}

      <input
        id={id}
        aria-describedby={hintId}
        data-error={errorId}
        className="auth-input min-h-[48px] w-full rounded-[6px] border border-border-strong bg-surface px-3.5 py-2.5 text-base text-primary placeholder:text-muted"
        {...inputProps}
      />

      <p
        id={errorId}
        className="auth-error-msg items-center gap-1.5 text-xs font-medium text-status-error-text mt-0.5"
      >
        <svg
          width="14"
          height="14"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          role="img"
          aria-label="Error"
          className="shrink-0"
        >
          <circle cx="12" cy="12" r="10" />
          <line x1="12" y1="8" x2="12" y2="12" />
          <line x1="12" y1="16" x2="12.01" y2="16" />
        </svg>
        <span>{errorMessage}</span>
      </p>
    </div>
  )
}
