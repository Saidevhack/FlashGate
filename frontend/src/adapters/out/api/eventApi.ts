import type { EventItem } from '../../../domain/event/EventItem'
import type { EventLayout } from '../../../domain/event/EventLayout'
import { apiClient } from './apiClient'

export const eventApi = {
  listUpcoming: async (): Promise<EventItem[]> => {
    const { data } = await apiClient.get<EventItem[]>('/api/v1/events')
    return data
  },
  getLayout: async (eventId: number): Promise<EventLayout> => {
    const { data } = await apiClient.get<EventLayout>(`/api/v1/events/${eventId}/layout`)
    return data
  },
}
