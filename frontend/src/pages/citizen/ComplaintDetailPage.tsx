import { useParams } from 'react-router-dom'
import { useQuery } from '@tanstack/react-query'
import { getMyComplaint, getComplaint } from '@/services/complaintService'
import { useAuth } from '@/contexts/AuthContext'

export default function ComplaintDetailPage() {
  const { id } = useParams()
  const { hasRole } = useAuth()
  const isStaff = hasRole('ADMIN', 'INVESTIGATOR', 'AUDITOR', 'OFFICER')

  const { data, isLoading, isError } = useQuery({
    queryKey: ['complaint', id, isStaff],
    queryFn: () => (isStaff ? getComplaint(id!) : getMyComplaint(id!)),
    enabled: !!id,
  })

  if (isLoading) return <p>Loading…</p>
  if (isError || !data) return <p className="text-red-600">Complaint not found or access denied.</p>

  return (
    <div className="space-y-4 max-w-3xl">
      <div>
        <div className="text-sm text-slate-500">{data.complaintNumber}</div>
        <h1 className="text-2xl font-bold">{data.title}</h1>
      </div>
      <div className="flex flex-wrap gap-2 text-sm">
        <span className="bg-slate-100 px-2 py-1 rounded">{data.status}</span>
        <span className="bg-slate-100 px-2 py-1 rounded">{data.priority}</span>
        <span className="bg-slate-100 px-2 py-1 rounded">{data.category}</span>
      </div>
      <div className="bg-white border rounded-xl p-4 whitespace-pre-wrap text-slate-700">{data.description}</div>
      {data.location && <div className="text-sm text-slate-500">Location: {data.location}</div>}
      {data.incidentDate && <div className="text-sm text-slate-500">Incident date: {String(data.incidentDate)}</div>}
      {data.createdAt && <div className="text-sm text-slate-500">Submitted: {String(data.createdAt)}</div>}
    </div>
  )
}
