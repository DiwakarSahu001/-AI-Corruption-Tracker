import { useQuery } from '@tanstack/react-query'
import { myNotifications } from '@/services/notificationService'

export default function NotificationsPage() {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['notifications'],
    queryFn: () => myNotifications(),
  })
  const items = data?.content || data || []

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">Notifications</h1>
      {isLoading && <p>Loading…</p>}
      {isError && <p className="text-red-600 text-sm">Could not load notifications.</p>}
      <ul className="bg-white border rounded-xl divide-y">
        {(Array.isArray(items) ? items : []).map((n: any) => (
          <li key={n.id} className="px-4 py-3">
            <div className="font-medium text-sm">{n.title || n.type || 'Notification'}</div>
            <div className="text-slate-600 text-sm">{n.message || n.body}</div>
          </li>
        ))}
        {!isLoading && (!items || items.length === 0) && <li className="p-6 text-slate-500 text-sm">No notifications.</li>}
      </ul>
    </div>
  )
}
