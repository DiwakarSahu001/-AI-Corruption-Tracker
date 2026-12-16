import { useAuth } from '@/contexts/AuthContext'

export default function ProfilePage() {
  const { user } = useAuth()
  return (
    <div className="max-w-lg bg-white border rounded-xl p-6 space-y-2">
      <h1 className="text-2xl font-bold mb-4">Profile</h1>
      <div><span className="text-slate-500 text-sm">Email</span><div>{user?.email}</div></div>
      <div><span className="text-slate-500 text-sm">Role</span><div>{user?.role}</div></div>
      <div><span className="text-slate-500 text-sm">User ID</span><div className="text-xs break-all">{user?.userId}</div></div>
    </div>
  )
}
