import type { EventItem } from '../../../domain/event/EventItem'
import type { EventLayout } from '../../../domain/event/EventLayout'
import { apiClient } from './apiClient'

export type SeatMask = 'AVAILABLE' | 'HELD' | 'SELECTED' | 'BOOKED'

export interface SeatHold {
  holdId: string
  eventId: number
  userId: number
  seatIds: string[]
  expiresAtEpochMs: number
}

export const eventApi = {
  listUpcoming: async (): Promise<EventItem[]> => {
    const { data } = await apiClient.get<EventItem[]>('/api/v1/events')
    return data
  },
  getLayout: async (eventId: number): Promise<EventLayout> => {
    const { data } = await apiClient.get<EventLayout>(`/api/v1/events/${eventId}/layout`)
    return data
  },
  getSeatStatuses: async (eventId: number): Promise<Record<string, SeatMask>> => {
    const { data } = await apiClient.get<Record<string, SeatMask>>(
      `/api/v1/events/${eventId}/seats/status`,
    )
    return data
  },
  lockSeats: async (eventId: number, seatIds: string[]): Promise<SeatHold> => {
    const { data } = await apiClient.post<SeatHold>(
      `/api/v1/events/${eventId}/seats/lock`,
      { seatIds },
    )
    return data
  },
}
