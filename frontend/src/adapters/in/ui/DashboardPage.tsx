import { useEffect, useState } from 'react'
import {
  EVENT_COVER_IMAGES,
  EVENT_STATUS_LABELS,
  EVENT_STATUS_STYLES,
  UI_TEXT,
} from '../../../config/uiText'
import type { EventItem } from '../../../domain/event/EventItem'
import { eventApi } from '../../out/api/eventApi'
import { AppHeader } from './AppHeader'

interface DashboardPageProps {
  onNavigate: (path: string) => void
}

export function DashboardPage({ onNavigate }: DashboardPageProps) {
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
        if (active) setError(err instanceof Error ? err.message : UI_TEXT.loadShowsError)
      })
      .finally(() => {
        if (active) setLoading(false)
      })
    return () => {
      active = false
    }
  }, [])

  return (
    <div className="min-h-screen bg-canvas">
      <AppHeader onNavigate={onNavigate} />

      <main className="mx-auto max-w-[1200px] px-4 sm:px-6 py-8 space-y-6">
        <div className="fg-enter flex items-baseline justify-between gap-4">
          <h1 className="text-2xl font-bold tracking-[-0.02em] text-primary">
            {UI_TEXT.upcomingShows}
          </h1>
          {!loading && events.length > 0 && (
            <span className="text-xs font-mono tabular-nums text-muted">
              {events.length} {events.length === 1 ? 'show' : 'shows'}
            </span>
          )}
        </div>

        {error && (
          <div className="rounded-[6px] border border-status-error-border bg-status-error-bg px-4 py-3 text-sm text-status-error-text">
            {error}
          </div>
        )}

        {loading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {[1, 2, 3].map((item) => (
              <div
                key={item}
                className="overflow-hidden rounded-md border border-border-default bg-surface flex flex-col animate-pulse"
              >
                <div className="h-36 w-full bg-subtle" />
                <div className="p-5 space-y-4">
                  <div className="space-y-2">
                    <div className="h-5 w-3/4 rounded-sm bg-subtle" />
                    <div className="h-4 w-1/2 rounded-sm bg-subtle" />
                    <div className="h-3.5 w-1/3 rounded-sm bg-subtle" />
                  </div>
                  <div className="h-[42px] w-full rounded-[6px] bg-subtle" />
                </div>
              </div>
            ))}
          </div>
        ) : events.length === 0 ? (
          <div className="rounded-md border border-border-default bg-surface p-8 text-center">
            <p className="text-sm text-secondary">{UI_TEXT.noShows}</p>
          </div>
        ) : (
          <div className="fg-stagger grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {events.map((event) => {
              const isOnSale = event.status === 'ON_SALE'
              return (
                <article
                  key={event.id}
                  className="group overflow-hidden rounded-md border border-border-default hover:border-border-strong bg-surface flex flex-col justify-between transition-colors"
                >
                  <div className="relative h-40 bg-subtle overflow-hidden border-b border-border-default">
                    <img
                      src={EVENT_COVER_IMAGES[(event.id - 1) % EVENT_COVER_IMAGES.length]}
                      alt={event.title}
                      loading="lazy"
                      onError={(e) => {
                        e.currentTarget.src = '/flashgate-icon.png'
                        e.currentTarget.className = 'h-12 w-12 mx-auto my-14 opacity-80'
                      }}
                      className="h-full w-full object-cover transition-transform duration-300 ease-out group-hover:scale-[1.03]"
                    />
                    <span
                      className={`absolute top-3 left-3 inline-flex items-center rounded-sm border px-2 py-0.5 text-xs font-medium ${EVENT_STATUS_STYLES[event.status]}`}
                    >
                      {EVENT_STATUS_LABELS[event.status]}
                    </span>
                  </div>

                  <div className="p-5 flex-1 flex flex-col justify-between gap-4 text-center">
                    <div className="space-y-1.5 flex flex-col items-center">
                      <h2 className="text-lg font-bold tracking-[-0.01em] text-primary line-clamp-1">
                        {event.title}
                      </h2>
                      <p className="text-sm font-medium text-secondary">{event.venueName}</p>
                      <p className="text-xs text-muted font-mono tabular-nums pt-1">
                        {new Date(event.startsAt).toLocaleString('en-IN', {
                          dateStyle: 'medium',
                          timeStyle: 'short',
                        })}
                      </p>
                    </div>

                    <button
                      type="button"
                      disabled={!isOnSale}
                      onClick={() => onNavigate(`/events/${event.id}/queue`)}
                      className={`fg-btn w-full h-[42px] rounded-[6px] px-[18px] text-sm font-semibold focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus ${
                        isOnSale
                          ? 'bg-inverse hover:bg-primary/90 text-inverse-text cursor-pointer'
                          : 'bg-subtle text-muted border border-border-default cursor-not-allowed'
                      }`}
                    >
                      {isOnSale ? UI_TEXT.bookSeats : EVENT_STATUS_LABELS[event.status]}
                    </button>
                  </div>
                </article>
              )
            })}
          </div>
        )}
      </main>
    </div>
  )
}
