import { useEffect, useState } from 'react'
import type { QueueStatus } from '../../../domain/queue/QueueStatus'
import { queueApi } from '../../out/api/queueApi'

interface WaitingRoomPageProps {
  eventId: number
  onNavigate: (path: string) => void
}

export function WaitingRoomPage({ eventId, onNavigate }: WaitingRoomPageProps) {
  const [status, setStatus] = useState<QueueStatus | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true

    const poll = () => {
      queueApi
        .getStatus(eventId)
        .then((data) => {
          if (active) {
            if (data.state === 'PENDING_CHECKOUT' && data.holdId) {
              onNavigate(`/checkout/${data.holdId}`)
              return
            }
            if (data.state === 'ADMITTED') {
              onNavigate(`/events/${eventId}/seats`)
              return
            }
            setStatus(data)
            setError(null)
          }
        })
        .catch((err) => {
          if (active) setError(err instanceof Error ? err.message : 'Failed to check queue')
        })
    }

    poll()
    const timer = window.setInterval(poll, 2000)
    return () => {
      active = false
      window.clearInterval(timer)
    }
  }, [eventId])

  return (
    <div className="min-h-screen bg-canvas flex flex-col">
      <header className="h-[56px] bg-inverse text-inverse-text border-b border-secondary/30 px-4 sm:px-6 flex items-center justify-between">
        <button
          type="button"
          onClick={() => onNavigate('/dashboard')}
          className="flex items-center gap-2.5 cursor-pointer"
        >
          <img src="/flashgate-icon.png" alt="FlashGate" className="h-7 w-7" />
          <span className="text-base font-bold tracking-[-0.02em]">FlashGate</span>
        </button>

        <button
          type="button"
          onClick={() => onNavigate('/dashboard')}
          className="text-xs font-medium text-border-strong hover:text-inverse-text cursor-pointer"
        >
          Back to shows
        </button>
      </header>

      <main className="flex-1 flex items-center justify-center px-4 py-12">
        <div className="fg-enter w-full max-w-[440px] rounded-md border border-border-default bg-surface p-7 space-y-5 transition-colors hover:border-border-strong">
          <div className="flex items-center justify-between gap-3">
            <h1 className="text-xl font-bold tracking-[-0.02em] text-primary">
              Virtual waiting room
            </h1>
            <span className="inline-flex items-center gap-1.5 rounded-sm border border-seat-available-border bg-seat-available-bg px-2 py-0.5 text-xs font-medium text-seat-available-text">
              <span className="h-2 w-2 rounded-full bg-seat-available-border motion-safe:animate-pulse" aria-hidden="true" />
              Live
            </span>
          </div>

          {error && (
            <div role="alert" className="rounded-[6px] border border-status-error-border bg-status-error-bg px-3.5 py-2.5 text-sm text-status-error-text">
              {error}
            </div>
          )}

          {!status ? (
            <div className="space-y-3 py-2" aria-live="polite">
              <div className="h-4 w-32 rounded-sm bg-subtle motion-safe:animate-pulse" />
              <div className="h-8 w-20 rounded-sm bg-subtle motion-safe:animate-pulse" />
              <p className="text-xs text-muted">Joining queue...</p>
            </div>
          ) : status.state === 'ADMITTED' ? (
            <div className="fg-stagger space-y-4">
              <p className="text-sm text-secondary">
                You&apos;re in! Your browsing window is active.
              </p>
              <button
                type="button"
                onClick={() => onNavigate(`/events/${eventId}/seats`)}
                className="fg-btn w-full min-h-[44px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text hover:opacity-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer"
              >
                Select seats
              </button>
            </div>
          ) : (
            <div className="fg-stagger space-y-3" aria-live="polite">
              <div>
                <p className="text-xs text-muted">Your queue position</p>
                <p className="mt-1 font-mono text-3xl font-bold tabular-nums text-primary">
                  #{status.position ?? 1}
                </p>
              </div>
              <div className="h-1.5 w-full rounded-full bg-subtle overflow-hidden">
                <div className="fg-bar-fill h-full w-2/3 rounded-full bg-brand-primary" />
              </div>
              <p className="text-xs text-secondary">
                Refreshing automatically every 2 seconds. Keep this tab open to hold your spot.
              </p>
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
