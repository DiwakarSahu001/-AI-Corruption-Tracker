import { api } from '@/api/client'

export async function myNotifications(page = 0, size = 20) {
  const { data } = await api.get('/api/notifications/my', { params: { page, size } })
  return data
}

export async function markRead(id: string) {
  await api.patch(`/api/notifications/${id}/read`)
}
