import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { createComplaint } from '@/services/complaintService'
import { classifyComplaint } from '@/services/aiService'
import toast from 'react-hot-toast'

const CATEGORIES = [
  'BRIBERY', 'FRAUD', 'EMBEZZLEMENT', 'ABUSE_OF_POWER', 'CORRUPTION',
  'NEPOTISM', 'FORGERY', 'MONEY_LAUNDERING', 'PROCUREMENT_FRAUD', 'DISCRIMINATION', 'OTHER',
]

function todayIso() {
  return new Date().toISOString().slice(0, 10)
}

export default function NewComplaintPage() {
  const navigate = useNavigate()
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [category, setCategory] = useState('OTHER')
  const [priority, setPriority] = useState('MEDIUM')
  const [location, setLocation] = useState('')
  const [incidentDate, setIncidentDate] = useState(todayIso())
  const [loading, setLoading] = useState(false)
  const [aiHint, setAiHint] = useState<{ category?: string; priority?: string; confidence?: number } | null>(null)

  async function suggestAi() {
    if (!title || !description) {
      toast.error('Enter title and description first')
      return
    }
    try {
      const res = await classifyComplaint(title, description)
      setAiHint(res)
      if (res.category) setCategory(res.category)
      if (res.priority) setPriority(res.priority)
      toast.success('AI suggestion applied (you can override)')
    } catch {
      toast.error('AI classification unavailable')
    }
  }

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault()
    if (!location.trim()) {
      toast.error('Location is required')
      return
    }
    if (!incidentDate) {
      toast.error('Incident date is required')
      return
    }
    setLoading(true)
    try {
      const created = await createComplaint({
        title,
        description,
        category,
        priority,
        location: location.trim(),
        incidentDate,
      })
      toast.success(`Submitted: ${created.complaintNumber || created.id}`)
      navigate(`/app/complaints/${created.id}`)
    } catch {
      toast.error('Submission failed. Check required fields and auth.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-2xl space-y-4">
      <h1 className="text-2xl font-bold">Submit complaint</h1>
      <p className="text-sm text-slate-500">
        Provide accurate information. False reports may have legal consequences. AI suggestions are assistive only.
      </p>
      <form onSubmit={onSubmit} className="bg-white border rounded-xl p-6 space-y-4 shadow-sm">
        <div>
          <label className="block text-sm font-medium mb-1">Title *</label>
          <input className="w-full border rounded-lg px-3 py-2" required maxLength={300} value={title} onChange={(e) => setTitle(e.target.value)} />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Description *</label>
          <textarea className="w-full border rounded-lg px-3 py-2 min-h-[140px]" required value={description} onChange={(e) => setDescription(e.target.value)} />
        </div>
        <div className="grid sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Category *</label>
            <select className="w-full border rounded-lg px-3 py-2" value={category} onChange={(e) => setCategory(e.target.value)}>
              {CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Priority *</label>
            <select className="w-full border rounded-lg px-3 py-2" value={priority} onChange={(e) => setPriority(e.target.value)}>
              {['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].map((p) => <option key={p} value={p}>{p}</option>)}
            </select>
          </div>
        </div>
        <div className="grid sm:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Location *</label>
            <input className="w-full border rounded-lg px-3 py-2" required value={location} onChange={(e) => setLocation(e.target.value)} placeholder="City / area" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Incident date *</label>
            <input className="w-full border rounded-lg px-3 py-2" type="date" required max={todayIso()} value={incidentDate} onChange={(e) => setIncidentDate(e.target.value)} />
          </div>
        </div>
        <div className="flex flex-wrap gap-2">
          <button type="button" onClick={suggestAi} className="border px-4 py-2 rounded-lg text-sm">AI suggest category/priority</button>
          {aiHint && (
            <span className="text-xs text-slate-500 self-center">
              AI: {aiHint.category} / {aiHint.priority} (confidence {aiHint.confidence?.toFixed?.(2) ?? '—'})
            </span>
          )}
        </div>
        <button disabled={loading} className="bg-brand-600 text-white px-5 py-2.5 rounded-lg font-medium disabled:opacity-60">
          {loading ? 'Submitting…' : 'Submit complaint'}
        </button>
      </form>
    </div>
  )
}
