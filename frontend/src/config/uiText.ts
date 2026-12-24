import type { EventItem } from '../domain/event/EventItem'

export const EVENT_STATUS_LABELS: Record<EventItem['status'], string> = {
  ON_SALE: 'On sale',
  SOLD_OUT: 'Sold out',
  CLOSED: 'Closed',
  DRAFT: 'Draft',
}

export const EVENT_STATUS_STYLES: Record<EventItem['status'], string> = {
  ON_SALE: 'bg-seat-available-bg text-seat-available-text border-seat-available-border',
  SOLD_OUT: 'bg-status-error-bg text-status-error-text border-status-error-border',
  CLOSED: 'bg-subtle text-secondary border-border-default',
  DRAFT: 'bg-subtle text-muted border-border-default',
}

export const EVENT_COVER_IMAGES = [
  'https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?auto=format&fit=crop&w=900&q=80',
  'https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=900&q=80',
  'https://images.unsplash.com/photo-1514525253161-7a46d19cd819?auto=format&fit=crop&w=900&q=80',
] as const

export const UI_TEXT = {
  brandName: 'FlashGate',
  logout: 'Log out',
  upcomingShows: 'Upcoming shows',
  noShows: 'No upcoming shows available.',
  bookSeats: 'Book seats',
  loadShowsError: 'Failed to load shows',
} as const

