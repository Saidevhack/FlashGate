import type { EventItem } from './EventItem'

export interface VenueSeat {
  id: number
  eventId: number
  seatId: string
  rowLabel: string
  seatNumber: number
  tier: string
  pricePaise: number
}

export interface EventLayout {
  event: EventItem
  seats: VenueSeat[]
}

