export interface QueueStatus {
  state: 'WAITING' | 'ADMITTED'
  position: number | null
  expiresAtEpochMs: number | null
}

