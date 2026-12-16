import { api } from '@/api/client'
import type { Complaint, PageResponse } from '@/types'

export interface CreateComplaintPayload {
  title: string
  description: string
  category: string
  priority: string
  location: string
  incidentDate: string // YYYY-MM-DD
}

export async function createComplaint(body: CreateComplaintPayload) {
  const { data } = await api.post('/api/complaints', body)
  return data
}

export async function myComplaints(page = 0, size = 10) {
  const { data } = await api.get<PageResponse<Complaint>>('/api/complaints/my', {
    params: { page, size },
  })
  return data
}

export async function getMyComplaint(id: string) {
  const { data } = await api.get<Complaint>(`/api/complaints/my/${id}`)
  return data
}

export async function getComplaint(id: string) {
  const { data } = await api.get<Complaint>(`/api/complaints/${id}`)
  return data
}

export async function listComplaints(params?: Record<string, string | number>) {
  const { data } = await api.get('/api/complaints', { params })
  return data
}

export async function listAssigned(params?: Record<string, string | number>) {
  const { data } = await api.get('/api/complaints/assigned', { params })
  return data
}
