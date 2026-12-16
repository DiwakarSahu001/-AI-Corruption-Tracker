import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { myComplaints } from '@/services/complaintService'

export default function DashboardPage() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['my-complaints'],
    queryFn: () => myComplaints(0, 5),
  })

  const list = data?.content || []

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Dashboard</h1>
        <p className="text-slate-500 text-sm">Overview of your complaints</p>
      </div>

      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {[
          { label: 'Total (page)', value: data?.totalElements ?? '—' },
          { label: 'Loaded', value: list.length },
          { label: 'Pending', value: list.filter((c) => c.status === 'SUBMITTED' || c.status === 'PENDING').length },
          { label: 'Resolved', value: list.filter((c) => c.status === 'RESOLVED').length },
        ].map((c) => (
          <div key={c.label} className="bg-white border rounded-xl p-4 shadow-sm">
            <div className="text-sm text-slate-500">{c.label}</div>
            <div className="text-2xl font-semibold mt-1">{c.value}</div>
          </div>
        ))}
      </div>

      <div className="bg-white border rounded-xl shadow-sm">
        <div className="px-4 py-3 border-b flex justify-between items-center">
          <h2 className="font-semibold">Recent complaints</h2>
          <Link to="/app/complaints" className="text-sm text-brand-600">View all</Link>
        </div>
        {isLoading && <div className="p-4 text-slate-500">Loading…</div>}
        {isError && <div className="p-4 text-red-600 text-sm">Could not load complaints. Ensure Complaint Service and Gateway are running.</div>}
        {!isLoading && list.length === 0 && <div className="p-6 text-slate-500 text-sm">No complaints yet. <Link className="text-brand-600" to="/app/complaints/new">Submit one</Link>.</div>}
        <ul className="divide-y">
          {list.map((c) => (
            <li key={c.id} className="px-4 py-3 flex justify-between gap-3">
              <div>
                <Link to={`/app/complaints/${c.id}`} className="font-medium hover:text-brand-600">{c.title}</Link>
                <div className="text-xs text-slate-500">{c.complaintNumber || c.id}</div>
              </div>
              <span className="text-xs bg-slate-100 px-2 py-1 rounded h-fit">{c.status || '—'}</span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  )
}
