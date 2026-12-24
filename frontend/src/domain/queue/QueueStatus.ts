export interface QueueStatus {
  state: 'WAITING' | 'ADMITTED' | 'PENDING_CHECKOUT'
  position: number | null
  expiresAtEpochMs: number | null
  holdId?: string | null
}

