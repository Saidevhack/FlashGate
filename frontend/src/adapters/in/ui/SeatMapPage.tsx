import { useEffect, useMemo, useState } from 'react'
import type { EventLayout, VenueSeat } from '../../../domain/event/EventLayout'
import { eventApi } from '../../out/api/eventApi'

interface SeatMapPageProps {
  eventId: number
  onNavigate: (path: string) => void
}

const TIER_LABELS: Record<string, string> = {
  NORMAL: 'Normal',
  GOLD: 'Gold',
  RECLINER: 'Recliner',
}

export function SeatMapPage({ eventId, onNavigate }: SeatMapPageProps) {
  const [layout, setLayout] = useState<EventLayout | null>(null)
  const [selectedSeats, setSelectedSeats] = useState<string[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    eventApi
      .getLayout(eventId)
      .then((data) => {
        if (active) setLayout(data)
      })
      .catch((err) => {
        if (active) setError(err instanceof Error ? err.message : 'Failed to load seat map')
      })
    return () => {
      active = false
    }
  }, [eventId])

  const rows = useMemo(() => {
    if (!layout) return []
    const grouped = new Map<string, VenueSeat[]>()
    for (const seat of layout.seats) {
      const list = grouped.get(seat.rowLabel) ?? []
      list.push(seat)
      grouped.set(seat.rowLabel, list)
    }
    return Array.from(grouped.entries())
  }, [layout])

  const toggleSeat = (seatId: string) => {
    setSelectedSeats((prev) =>
      prev.includes(seatId) ? prev.filter((id) => id !== seatId) : [...prev, seatId],
    )
  }

  const totalPaise = useMemo(() => {
    if (!layout) return 0
    const seatMap = new Map(layout.seats.map((s) => [s.seatId, s.pricePaise]))
    return selectedSeats.reduce((sum, id) => sum + (seatMap.get(id) ?? 0), 0)
  }, [layout, selectedSeats])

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

        <button
          type="button"
          onClick={() => onNavigate('/dashboard')}
          className="text-xs font-medium text-border-strong hover:text-inverse-text cursor-pointer"
        >
          Back to shows
        </button>
      </header>

      <main className="mx-auto max-w-[1200px] px-4 sm:px-6 py-8 space-y-6">
        {error && (
          <div className="rounded-[6px] border border-status-error-border bg-status-error-bg px-4 py-3 text-sm text-status-error-text">
            {error}
          </div>
        )}

        {!layout ? (
          <p className="text-sm text-secondary">Loading seat map...</p>
        ) : (
          <>
            <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-3">
              <div>
                <h1 className="text-2xl font-bold tracking-[-0.02em] text-primary">
                  {layout.event.title}
                </h1>
                <p className="mt-1 text-sm text-secondary">{layout.event.venueName}</p>
              </div>

              <div className="flex flex-wrap items-center gap-4 text-xs text-secondary">
                <span className="flex items-center gap-1.5">
                  <span className="h-3.5 w-3.5 rounded-sm border border-seat-available-border bg-seat-available-bg" />
                  Available
                </span>
                <span className="flex items-center gap-1.5">
                  <span className="h-3.5 w-3.5 rounded-sm border border-seat-selected-border bg-seat-selected-bg" />
                  Selected
                </span>
                <span className="flex items-center gap-1.5">
                  <span className="h-3.5 w-3.5 rounded-sm border border-seat-held-border bg-seat-held-bg" />
                  Held
                </span>
                <span className="flex items-center gap-1.5">
                  <span className="h-3.5 w-3.5 rounded-sm border border-seat-booked-border bg-seat-booked-bg" />
                  Booked
                </span>
              </div>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-[1fr_340px] gap-6 items-start">
              <section className="rounded-md border border-border-default bg-surface p-6 overflow-x-auto">
                <div className="mb-6 rounded-sm bg-subtle py-1.5 text-center text-xs font-medium text-secondary">
                  Screen this way
                </div>

                <div className="space-y-2 min-w-max">
                  {rows.map(([rowLabel, seats], idx) => {
                    const prevTier = idx > 0 ? rows[idx - 1][1][0]?.tier : null
                    const currentTier = seats[0]?.tier
                    const showTierHeader = currentTier && currentTier !== prevTier
                    const priceInr = seats[0] ? Math.round(seats[0].pricePaise / 100) : 0

                    return (
                      <div key={rowLabel} className="space-y-2">
                        {showTierHeader && (
                          <div className="pt-2 pb-1 text-xs font-medium text-muted border-b border-border-default flex items-center justify-between">
                            <span>{TIER_LABELS[currentTier] ?? currentTier}</span>
                            <span className="font-mono tabular-nums">₹{priceInr}</span>
                          </div>
                        )}
                        <div className="flex items-center gap-2">
                          <span className="w-5 text-xs font-mono font-semibold text-muted">
                            {rowLabel}
                          </span>
                          <div className="flex gap-[6px]">
                            {seats.map((seat, seatIdx) => {
                              const isSelected = selectedSeats.includes(seat.seatId)
                              return (
                                <button
                                  key={seat.seatId}
                                  type="button"
                                  onClick={() => toggleSeat(seat.seatId)}
                                  className={`h-[32px] w-[32px] rounded-sm border-[1.5px] font-mono text-xs font-semibold cursor-pointer ${
                                    seatIdx === 7 ? 'ml-4' : ''
                                  } ${
                                    isSelected
                                      ? 'bg-seat-selected-bg border-seat-selected-border text-seat-selected-text'
                                      : 'bg-seat-available-bg border-seat-available-border text-seat-available-text'
                                  }`}
                                >
                                  {seat.seatNumber}
                                </button>
                              )
                            })}
                          </div>
                        </div>
                      </div>
                    )
                  })}
                </div>
              </section>

              <aside className="rounded-md border border-border-default bg-surface p-5 space-y-4 lg:sticky lg:top-6">
                <h2 className="text-lg font-semibold tracking-[-0.01em] text-primary">
                  Selected seats
                </h2>

                {selectedSeats.length === 0 ? (
                  <p className="text-sm text-secondary">Click available seats to select them.</p>
                ) : (
                  <div className="space-y-3">
                    <p className="font-mono text-sm text-primary">
                      {selectedSeats.join(', ')}
                    </p>
                    <div className="flex items-center justify-between border-t border-border-default pt-3">
                      <span className="text-sm text-secondary">Total</span>
                      <span className="font-mono text-lg font-bold tabular-nums text-primary">
                        ₹{(totalPaise / 100).toLocaleString('en-IN')}
                      </span>
                    </div>
                  </div>
                )}

                <button
                  type="button"
                  disabled={selectedSeats.length === 0}
                  className="w-full h-[42px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text cursor-pointer disabled:opacity-50"
                >
                  Lock seats
                </button>
              </aside>
            </div>
          </>
        )}
      </main>
    </div>
  )
}
