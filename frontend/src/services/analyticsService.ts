import { api } from '@/api/client'

export async function getDashboard() {
  const { data } = await api.get('/api/analytics/dashboard')
  return data
}

export async function getOverview() {
  const { data } = await api.get('/api/analytics/overview')
  return data
}

export async function getCategories() {
  const { data } = await api.get('/api/analytics/categories')
  return data
}

export async function getMonthlyTrends() {
  const { data } = await api.get('/api/analytics/monthly-trends')
  return data
}
