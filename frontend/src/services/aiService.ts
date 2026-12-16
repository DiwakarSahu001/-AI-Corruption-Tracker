import { api } from '@/api/client'

export async function classifyComplaint(title: string, description: string) {
  const { data } = await api.post('/api/ai/classify', { title, description })
  return data
}

export async function askRag(question: string, conversationId?: string) {
  const { data } = await api.post('/api/rag/ask', { question, conversationId, topK: 5 })
  return data
}
