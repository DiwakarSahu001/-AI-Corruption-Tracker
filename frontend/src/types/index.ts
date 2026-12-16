export type Role = 'CITIZEN' | 'INVESTIGATOR' | 'ADMIN' | 'AUDITOR' | 'OFFICER'

export interface AuthUser {
  userId: string
  email: string
  role: Role
  accessToken: string
  refreshToken?: string
}

export interface Complaint {
  id: string
  complaintNumber?: string
  title: string
  description: string
  category?: string
  priority?: string
  status?: string
  createdAt?: string
  location?: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}
