export interface EventItem {
  id: number
  title: string
  venueName: string
  startsAt: string
  status: 'DRAFT' | 'ON_SALE' | 'SOLD_OUT' | 'CLOSED'
}

