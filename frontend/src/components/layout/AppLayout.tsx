import { Link, NavLink, Outlet, Navigate } from 'react-router-dom'
import { useAuth } from '@/contexts/AuthContext'
import {
  LayoutDashboard, FileText, PlusCircle, Bell, User, BarChart3, Shield, Bot, Search
} from 'lucide-react'

const linkClass = ({ isActive }: { isActive: boolean }) =>
  `flex items-center gap-2 px-3 py-2 rounded-md text-sm ${isActive ? 'bg-brand-600 text-white' : 'text-slate-700 hover:bg-slate-100'}`

export default function AppLayout() {
  const { user, logout, hasRole } = useAuth()
  if (!user) return <Navigate to="/login" replace />

  const isStaff = hasRole('ADMIN', 'INVESTIGATOR', 'AUDITOR', 'OFFICER')

  return (
    <div className="min-h-screen flex bg-slate-50">
      <aside className="w-64 bg-white border-r border-slate-200 hidden md:flex flex-col">
        <div className="p-4 border-b flex items-center gap-2 font-semibold text-brand-700">
          <Shield className="w-5 h-5" /> Corruption Tracker
        </div>
        <nav className="p-3 space-y-1 flex-1">
          <NavLink to="/app" end className={linkClass}><LayoutDashboard className="w-4 h-4" /> Overview</NavLink>
          <NavLink to="/app/complaints" className={linkClass}><FileText className="w-4 h-4" /> My Complaints</NavLink>
          <NavLink to="/app/complaints/new" className={linkClass}><PlusCircle className="w-4 h-4" /> Submit Complaint</NavLink>
          <NavLink to="/app/notifications" className={linkClass}><Bell className="w-4 h-4" /> Notifications</NavLink>
          {isStaff && (
            <>
              <div className="text-xs text-slate-400 px-3 pt-4">Staff</div>
              <NavLink to="/app/analytics" className={linkClass}><BarChart3 className="w-4 h-4" /> Analytics</NavLink>
              <NavLink to="/app/ai" className={linkClass}><Bot className="w-4 h-4" /> AI Tools</NavLink>
              <NavLink to="/app/duplicates" className={linkClass}><Search className="w-4 h-4" /> Duplicates</NavLink>
            </>
          )}
          <NavLink to="/app/profile" className={linkClass}><User className="w-4 h-4" /> Profile</NavLink>
        </nav>
        <div className="p-3 border-t text-sm">
          <div className="text-slate-600 truncate">{user.email}</div>
          <div className="text-xs text-slate-400 mb-2">{user.role}</div>
          <button onClick={logout} className="text-red-600 hover:underline">Logout</button>
        </div>
      </aside>
      <div className="flex-1 flex flex-col min-w-0">
        <header className="bg-white border-b px-4 py-3 flex items-center justify-between md:justify-end">
          <Link to="/app" className="md:hidden font-semibold text-brand-700">CT</Link>
          <span className="text-sm text-slate-500">Secure investigation platform</span>
        </header>
        <main className="p-4 md:p-6 max-w-6xl w-full mx-auto">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
