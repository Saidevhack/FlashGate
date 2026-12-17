import type { EventItem } from '../../../domain/event/EventItem'
import { apiClient } from './apiClient'

export const eventApi = {
  listUpcoming: async (): Promise<EventItem[]> => {
    const { data } = await apiClient.get<EventItem[]>('/api/v1/events')
    return data
  },
}

