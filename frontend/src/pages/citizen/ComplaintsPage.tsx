import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { myComplaints } from '@/services/complaintService'

export default function ComplaintsPage() {
  const { data, isLoading } = useQuery({
    queryKey: ['my-complaints-all'],
    queryFn: () => myComplaints(0, 50),
  })
  const list = data?.content || []

  return (
    <div className="space-y-4">
      <div className="flex justify-between items-center">
        <h1 className="text-2xl font-bold">My Complaints</h1>
        <Link to="/app/complaints/new" className="bg-brand-600 text-white px-4 py-2 rounded-lg text-sm">New complaint</Link>
      </div>
      {isLoading && <p className="text-slate-500">Loading…</p>}
      <div className="bg-white border rounded-xl overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-left">
            <tr>
              <th className="px-4 py-2">Number</th>
              <th className="px-4 py-2">Title</th>
              <th className="px-4 py-2">Status</th>
              <th className="px-4 py-2">Priority</th>
            </tr>
          </thead>
          <tbody>
            {list.map((c) => (
              <tr key={c.id} className="border-t">
                <td className="px-4 py-2 text-slate-500">{c.complaintNumber || '—'}</td>
                <td className="px-4 py-2"><Link className="text-brand-600" to={`/app/complaints/${c.id}`}>{c.title}</Link></td>
                <td className="px-4 py-2">{c.status || '—'}</td>
                <td className="px-4 py-2">{c.priority || '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
        {list.length === 0 && !isLoading && <div className="p-6 text-slate-500">No complaints found.</div>}
      </div>
    </div>
  )
}
