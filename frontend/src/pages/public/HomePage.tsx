import { Link } from 'react-router-dom'
import { Shield, FileText, Search, Bell } from 'lucide-react'

export default function HomePage() {
  return (
    <div>
      <section className="bg-gradient-to-br from-brand-700 to-brand-900 text-white">
        <div className="max-w-6xl mx-auto px-4 py-20 grid md:grid-cols-2 gap-10 items-center">
          <div>
            <h1 className="text-4xl md:text-5xl font-bold leading-tight">Report corruption. Track investigations. Build trust.</h1>
            <p className="mt-4 text-brand-100 text-lg">
              A secure digital platform for citizens to report suspected misconduct and for authorized officers to investigate with AI decision-support tools.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link to="/register" className="bg-white text-brand-700 px-5 py-2.5 rounded-lg font-semibold">Report Corruption</Link>
              <Link to="/how-it-works" className="border border-white/40 px-5 py-2.5 rounded-lg">How it works</Link>
            </div>
          </div>
          <div className="bg-white/10 backdrop-blur rounded-2xl p-6 border border-white/20">
            <div className="text-sm uppercase tracking-wide text-brand-100 mb-3">Platform principles</div>
            <ul className="space-y-3 text-sm">
              <li>• Allegations are not findings of guilt</li>
              <li>• Role-based access and audit trails</li>
              <li>• AI assists officers — humans decide</li>
              <li>• Evidence handled with care</li>
            </ul>
          </div>
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4 py-16">
        <h2 className="text-2xl font-bold text-center mb-10">How it works</h2>
        <div className="grid md:grid-cols-3 gap-6">
          {[
            { icon: FileText, title: 'Submit a report', desc: 'Describe the incident, category and location with optional evidence.' },
            { icon: Search, title: 'Investigation', desc: 'Authorized officers review, request information and update status.' },
            { icon: Bell, title: 'Stay informed', desc: 'Receive notifications as your complaint progresses.' },
          ].map((s) => (
            <div key={s.title} className="bg-white rounded-xl border p-6 shadow-sm">
              <s.icon className="w-8 h-8 text-brand-600 mb-3" />
              <h3 className="font-semibold text-lg">{s.title}</h3>
              <p className="text-slate-600 mt-2 text-sm">{s.desc}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="bg-slate-100 py-12">
        <div className="max-w-6xl mx-auto px-4 text-center">
          <Shield className="w-10 h-10 text-brand-600 mx-auto mb-3" />
          <h2 className="text-xl font-bold">Secure by design</h2>
          <p className="text-slate-600 mt-2 max-w-2xl mx-auto">JWT authentication, service isolation, encrypted secrets, and human-in-the-loop AI workflows protect the integrity of investigations.</p>
        </div>
      </section>
    </div>
  )
}
