import type { QueueStatus } from '../../../domain/queue/QueueStatus'
import { apiClient } from './apiClient'

export const queueApi = {
  getStatus: async (eventId: number): Promise<QueueStatus> => {
    const { data } = await apiClient.get<QueueStatus>(`/api/v1/events/${eventId}/queue/status`)
    return data
  },
}

