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
        <div className="w-full max-w-[440px] rounded-md border border-border-default bg-surface p-7 space-y-5">
          <div className="flex items-center justify-between">
            <h1 className="text-xl font-bold tracking-[-0.02em] text-primary">
              Virtual waiting room
            </h1>
            <span className="flex items-center gap-1.5 text-xs font-medium text-seat-available-text">
              <span className="h-2 w-2 rounded-full bg-seat-available-border animate-ping" />
              Live
            </span>
          </div>

          {error && (
            <div className="rounded-[6px] border border-status-error-border bg-status-error-bg px-3 py-2 text-sm text-status-error-text">
              {error}
            </div>
          )}

          {!status ? (
            <p className="text-sm text-secondary">Joining queue...</p>
          ) : status.state === 'ADMITTED' ? (
            <div className="space-y-4">
              <p className="text-sm text-secondary">
                You&apos;re in! Your browsing window is active.
              </p>
              <button
                type="button"
                onClick={() => onNavigate(`/events/${eventId}/seats`)}
                className="w-full h-[42px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text cursor-pointer"
              >
                Select seats
              </button>
            </div>
          ) : (
            <div className="space-y-2">
              <p className="text-xs text-muted">Your queue position</p>
              <p className="font-mono text-2xl font-bold tabular-nums text-primary">
                #{status.position ?? 1}
              </p>
              <p className="text-xs text-secondary">
                Refreshing automatically every 2 seconds.
              </p>
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
