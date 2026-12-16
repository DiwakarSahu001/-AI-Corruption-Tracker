import { Link, Outlet } from 'react-router-dom'
import { Shield } from 'lucide-react'
import { useAuth } from '@/contexts/AuthContext'

export default function PublicLayout() {
  const { user, logout } = useAuth()
  return (
    <div className="min-h-screen flex flex-col">
      <header className="bg-brand-700 text-white shadow">
        <div className="max-w-6xl mx-auto px-4 py-3 flex items-center justify-between">
          <Link to="/" className="flex items-center gap-2 font-semibold text-lg">
            <Shield className="w-6 h-6" />
            Corruption Tracker
          </Link>
          <nav className="flex items-center gap-4 text-sm">
            <Link to="/about" className="hover:underline">About</Link>
            <Link to="/how-it-works" className="hover:underline">How it works</Link>
            <Link to="/faqs" className="hover:underline">FAQs</Link>
            {user ? (
              <>
                <Link to="/app" className="bg-white text-brand-700 px-3 py-1.5 rounded-md font-medium">Dashboard</Link>
                <button onClick={logout} className="hover:underline">Logout</button>
              </>
            ) : (
              <>
                <Link to="/login" className="hover:underline">Login</Link>
                <Link to="/register" className="bg-white text-brand-700 px-3 py-1.5 rounded-md font-medium">Register</Link>
              </>
            )}
          </nav>
        </div>
      </header>
      <main className="flex-1"><Outlet /></main>
      <footer className="bg-slate-900 text-slate-300 text-sm py-8">
        <div className="max-w-6xl mx-auto px-4 grid md:grid-cols-3 gap-6">
          <div>
            <div className="font-semibold text-white mb-2">Corruption Tracker</div>
            <p>Secure platform for citizens to report suspected corruption and track cases.</p>
          </div>
          <div>
            <div className="font-semibold text-white mb-2">Links</div>
            <div className="space-y-1">
              <div><Link to="/contact">Contact</Link></div>
              <div><Link to="/faqs">FAQs</Link></div>
            </div>
          </div>
          <div>
            <div className="font-semibold text-white mb-2">Disclaimer</div>
            <p>Reports are allegations pending investigation. The platform does not determine guilt.</p>
          </div>
        </div>
      </footer>
    </div>
  )
}
