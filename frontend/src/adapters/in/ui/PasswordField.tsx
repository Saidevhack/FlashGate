import { useState, type InputHTMLAttributes } from 'react'

interface PasswordFieldProps
  extends Omit<InputHTMLAttributes<HTMLInputElement>, 'id' | 'type' | 'className'> {
  id: string
  label: string
  hint?: string
  errorMessage: string
}

export function PasswordField({
  id,
  label,
  hint,
  errorMessage,
  ...inputProps
}: PasswordFieldProps) {
  const [visible, setVisible] = useState(false)
  const hintId = hint ? `${id}-hint` : undefined
  const errorId = `${id}-error`
  const warningId = `${id}-toggle-warning`

  return (
    <div className="auth-field flex flex-col gap-1">
      <div className="flex items-center justify-between gap-2">
        <label htmlFor={id} className="text-sm font-medium text-primary">
          {label}
        </label>
        <button
          type="button"
          aria-pressed={visible}
          aria-label={visible ? 'Hide password' : 'Show password'}
          aria-describedby={warningId}
          onClick={() => setVisible((prev) => !prev)}
          className="inline-flex min-h-[28px] items-center gap-1 rounded-[4px] px-1.5 text-xs font-medium text-brand-primary hover:text-brand-primary-hover focus-visible:outline-2 focus-visible:outline-border-focus cursor-pointer"
        >
          {visible ? (
            <>
              <svg
                width="14"
                height="14"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94" />
                <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19" />
                <line x1="1" y1="1" x2="23" y2="23" />
              </svg>
              Hide
            </>
          ) : (
            <>
              <svg
                width="14"
                height="14"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
              Show
            </>
          )}
        </button>
        <span id={warningId} className="visually-hidden">
          Warning: this will display your password on the screen.
        </span>
      </div>

      {hint && (
        <span id={hintId} className="auth-hint text-xs text-muted">
          {hint}
        </span>
      )}

      <input
        id={id}
        type={visible ? 'text' : 'password'}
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
