import { useQuery } from '@tanstack/react-query'
import { getDashboard } from '@/services/analyticsService'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts'

const COLORS = ['#1d4ed8', '#0ea5e9', '#14b8a6', '#f59e0b', '#ef4444', '#8b5cf6']

export default function AnalyticsPage() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['analytics-dashboard'],
    queryFn: getDashboard,
  })

  if (isLoading) return <p>Loading analytics…</p>
  if (isError) return <p className="text-red-600">Analytics unavailable. Ensure Analytics Service is running and you have ADMIN/AUDITOR role.</p>

  const overview = data?.overview || {}
  const categories = Object.entries(data?.categories || {}).map(([name, value]) => ({ name, value }))
  const monthly = Object.entries(data?.monthlyTrends || {}).map(([name, value]) => ({ name, value }))

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold">Analytics</h1>
      <div className="grid sm:grid-cols-4 gap-4">
        {[
          ['Total', overview.totalComplaints],
          ['Resolved', overview.resolved],
          ['Rejected', overview.rejected],
          ['Resolution rate', overview.resolutionRate != null ? `${(overview.resolutionRate * 100).toFixed(1)}%` : '—'],
        ].map(([label, val]) => (
          <div key={String(label)} className="bg-white border rounded-xl p-4">
            <div className="text-sm text-slate-500">{label}</div>
            <div className="text-2xl font-semibold">{val ?? '—'}</div>
          </div>
        ))}
      </div>

      <div className="grid lg:grid-cols-2 gap-6">
        <div className="bg-white border rounded-xl p-4 h-80">
          <h2 className="font-semibold mb-2">Monthly trends</h2>
          <ResponsiveContainer width="100%" height="90%">
            <BarChart data={monthly}>
              <XAxis dataKey="name" tick={{ fontSize: 11 }} />
              <YAxis allowDecimals={false} />
              <Tooltip />
              <Bar dataKey="value" fill="#1d4ed8" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
        <div className="bg-white border rounded-xl p-4 h-80">
          <h2 className="font-semibold mb-2">Categories</h2>
          <ResponsiveContainer width="100%" height="90%">
            <PieChart>
              <Pie data={categories} dataKey="value" nameKey="name" outerRadius={100} label>
                {categories.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  )
}
