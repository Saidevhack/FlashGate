import { useEffect, useState } from 'react'
import { apiClient } from '../../out/api/apiClient'

interface CheckoutPageProps {
  holdId: string
  onNavigate: (path: string) => void
}

interface BookingResponse {
  bookingId: number
  holdId: string
  eventId: number
  seatIds: string
  totalAmountPaise: number
  currency: string
  status: string
}

export function CheckoutPage({ holdId, onNavigate }: CheckoutPageProps) {
  const [booking, setBooking] = useState<BookingResponse | null>(null)
  const [paying, setPaying] = useState(false)
  const [cancelling, setCancelling] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    let active = true
    apiClient
      .post<BookingResponse>('/api/v1/bookings/checkout', { holdId })
      .then(({ data }) => {
        if (active) setBooking(data)
      })
      .catch(() => {
        if (active) setError('Hold expired or invalid. Please select seats again.')
      })
    return () => {
      active = false
    }
  }, [holdId])

  const handleConfirmPayment = async () => {
    if (!booking) return
    setPaying(true)
    setError(null)
    try {
      const { data } = await apiClient.post<BookingResponse>(
        `/api/v1/bookings/${booking.bookingId}/confirm`,
      )
      localStorage.removeItem(`flashgate-hold-${booking.eventId}`)
      setBooking(data)
    } catch {
      setError('Payment confirmation failed or seat already booked.')
    } finally {
      setPaying(false)
    }
  }

  const handleChangeSeats = async () => {
    if (!booking) return
    setCancelling(true)
    setError(null)
    try {
      await apiClient.post(`/api/v1/bookings/${booking.bookingId}/cancel`)
      localStorage.removeItem(`flashgate-hold-${booking.eventId}`)
      onNavigate(`/events/${booking.eventId}/queue`)
    } catch {
      setError('Could not release held seats. Please try again.')
    } finally {
      setCancelling(false)
    }
  }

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
          <h1 className="text-xl font-bold tracking-[-0.02em] text-primary">
            Checkout
          </h1>

          {error && (
            <div role="alert" className="rounded-[6px] border border-status-error-border bg-status-error-bg px-3.5 py-2.5 text-sm text-status-error-text">
              {error}
            </div>
          )}

          {!booking ? (
            !error && (
              <div className="space-y-3 py-2" aria-live="polite">
                <div className="h-4 w-24 rounded-sm bg-subtle motion-safe:animate-pulse" />
                <div className="h-6 w-40 rounded-sm bg-subtle motion-safe:animate-pulse" />
                <div className="h-[44px] w-full rounded-[6px] bg-subtle motion-safe:animate-pulse" />
              </div>
            )
          ) : booking.status === 'CONFIRMED' ? (
            <div className="fg-stagger space-y-4">
              <div className="flex items-center gap-2 rounded-sm border border-seat-available-border bg-seat-available-bg px-3.5 py-2.5 text-sm font-medium text-seat-available-text">
                <svg
                  width="16"
                  height="16"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2.5"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  aria-hidden="true"
                  className="shrink-0"
                >
                  <polyline points="20 6 9 17 4 12" />
                </svg>
                Booking confirmed
              </div>
              <p className="font-mono text-xs text-secondary tabular-nums">
                Booking #{booking.bookingId} • Seats: {booking.seatIds}
              </p>
              <div className="space-y-2">
                <button
                  type="button"
                  onClick={() => onNavigate('/dashboard')}
                  className="fg-btn w-full min-h-[44px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text hover:opacity-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer"
                >
                  Done
                </button>
                <button
                  type="button"
                  onClick={() => onNavigate(`/events/${booking.eventId}/queue`)}
                  className="fg-btn w-full min-h-[44px] rounded-[6px] border border-border-strong bg-surface px-[18px] text-sm font-semibold text-primary hover:bg-subtle focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer"
                >
                  Book more seats
                </button>
              </div>
            </div>
          ) : (
            <div className="fg-stagger space-y-4">
              <div className="space-y-1 text-sm">
                <p className="text-secondary">Seats</p>
                <p className="font-mono text-primary">{booking.seatIds}</p>
              </div>
              <div className="flex items-center justify-between border-t border-border-default pt-3">
                <span className="text-sm text-secondary">Total</span>
                <span className="font-mono text-lg font-bold tabular-nums text-primary">
                  ₹{(booking.totalAmountPaise / 100).toLocaleString('en-IN')}
                </span>
              </div>
              <div className="space-y-2">
                <button
                  type="button"
                  disabled={paying || cancelling}
                  onClick={handleConfirmPayment}
                  className="fg-btn w-full min-h-[44px] rounded-[6px] bg-inverse px-[18px] text-sm font-semibold text-inverse-text hover:opacity-95 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {paying ? 'Confirming...' : 'Confirm & pay'}
                </button>
                <button
                  type="button"
                  disabled={paying || cancelling}
                  onClick={handleChangeSeats}
                  className="fg-btn w-full min-h-[44px] rounded-[6px] border border-border-strong bg-surface px-[18px] text-sm font-semibold text-primary hover:bg-subtle focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-border-focus cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {cancelling ? 'Releasing...' : 'Change seats'}
                </button>
              </div>
            </div>
          )}
        </div>
      </main>
    </div>
  )
}

