import { useEffect, useState } from 'react'
import type { EventItem } from '../../../domain/event/EventItem'
import { eventApi } from '../../out/api/eventApi'
import { useAuthStore } from '../../out/store/useAuthStore'

interface DashboardPageProps {
  onNavigate: (path: string) => void
}

const STATUS_LABELS: Record<EventItem['status'], string> = {
  ON_SALE: 'On sale',
  SOLD_OUT: 'Sold out',
  CLOSED: 'Closed',
  DRAFT: 'Draft',
}

export function DashboardPage({ onNavigate }: DashboardPageProps) {
  const user = useAuthStore((s) => s.user)
  const logout = useAuthStore((s) => s.logout)

  const [events, setEvents] = useState<EventItem[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    eventApi
      .listUpcoming()
      .then((data) => {
        if (active) setEvents(data)
      })
      .catch((err) => {
        if (active) setError(err instanceof Error ? err.message : 'Failed to load shows')
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  const handleLogout = () => {
    logout()
    onNavigate('/auth/login')
  }

  return (
    <div className="min-h-screen bg-canvas">
      <header className="h-[56px] bg-inverse text-inverse-text border-b border-secondary/30 px-4 sm:px-6 flex items-center justify-between">
        <button
          type="button"
          onClick={() => onNavigate('/dashboard')}
          className="flex items-center gap-2.5 cursor-pointer"
        >
          <img src="/flashgate-icon.png" alt="FlashGate" className="h-7 w-7" />
          <span className="text-base font-bold tracking-[-0.02em]">FlashGate</span>
        </button>

        <div className="flex items-center gap-4 text-sm">
          <span className="text-border-strong hidden sm:inline">{user?.name}</span>
          <button
            type="button"
            onClick={handleLogout}
            className="rounded-[6px] border border-secondary/50 px-3 py-1.5 text-xs font-medium text-inverse-text cursor-pointer"
          >
            Log out
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-[1200px] px-4 sm:px-6 py-8 space-y-6">
        <h1 className="text-2xl font-bold tracking-[-0.02em] text-primary">
          Upcoming shows
        </h1>

        {error && (
          <div className="rounded-[6px] border border-status-error-border bg-status-error-bg px-4 py-3 text-sm text-status-error-text">
            {error}
          </div>
        )}

        {loading ? (
          <p className="text-sm text-secondary">Loading shows...</p>
        ) : events.length === 0 ? (
          <p className="text-sm text-secondary">No upcoming shows available.</p>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {events.map((event) => (
              <article
                key={event.id}
                className="min-h-[168px] rounded-md border border-border-default hover:border-border-strong bg-surface p-5 flex flex-col justify-between gap-3"
              >
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2 text-xs">
                    <span className="font-medium text-seat-available-text">
                      {STATUS_LABELS[event.status]}
                    </span>
                    <span className="text-muted font-mono tabular-nums">
                      {new Date(event.startsAt).toLocaleString('en-IN', {
                        dateStyle: 'medium',
                        timeStyle: 'short',
                      })}
                    </span>
                  </div>
                  <h2 className="text-lg font-semibold tracking-[-0.01em] text-primary">
                    {event.title}
                  </h2>
                  <p className="text-sm text-secondary">{event.venueName}</p>
                </div>

                <button
                  type="button"
                  onClick={() => onNavigate(`/events/${event.id}/queue`)}
                  className="w-full h-[42px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text cursor-pointer"
                >
                  Book seats
                </button>
              </article>
            ))}
          </div>
        )}
      </main>
    </div>
  )
}
