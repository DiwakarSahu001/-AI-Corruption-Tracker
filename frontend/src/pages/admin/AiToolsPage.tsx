import { useState } from 'react'
import { classifyComplaint, askRag } from '@/services/aiService'
import toast from 'react-hot-toast'

export default function AiToolsPage() {
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [classifyResult, setClassifyResult] = useState<any>(null)
  const [question, setQuestion] = useState('')
  const [ragAnswer, setRagAnswer] = useState<any>(null)

  async function runClassify() {
    try {
      const res = await classifyComplaint(title, description)
      setClassifyResult(res)
    } catch {
      toast.error('Classification failed')
    }
  }

  async function runRag() {
    try {
      const res = await askRag(question)
      setRagAnswer(res)
    } catch {
      toast.error('RAG request failed (ADMIN/INVESTIGATOR only)')
    }
  }

  return (
    <div className="space-y-8 max-w-3xl">
      <h1 className="text-2xl font-bold">AI Tools</h1>
      <p className="text-sm text-slate-500">Decision-support only. Never treats AI output as a finding of guilt.</p>

      <section className="bg-white border rounded-xl p-5 space-y-3">
        <h2 className="font-semibold">Complaint classification</h2>
        <input className="w-full border rounded-lg px-3 py-2" placeholder="Title" value={title} onChange={(e) => setTitle(e.target.value)} />
        <textarea className="w-full border rounded-lg px-3 py-2 min-h-[100px]" placeholder="Description" value={description} onChange={(e) => setDescription(e.target.value)} />
        <button onClick={runClassify} className="bg-brand-600 text-white px-4 py-2 rounded-lg text-sm">Classify</button>
        {classifyResult && (
          <pre className="text-xs bg-slate-50 p-3 rounded overflow-auto">{JSON.stringify(classifyResult, null, 2)}</pre>
        )}
      </section>

      <section className="bg-white border rounded-xl p-5 space-y-3">
        <h2 className="font-semibold">RAG investigation assistant</h2>
        <textarea className="w-full border rounded-lg px-3 py-2 min-h-[80px]" placeholder="Ask about authorized complaints…" value={question} onChange={(e) => setQuestion(e.target.value)} />
        <button onClick={runRag} className="bg-brand-600 text-white px-4 py-2 rounded-lg text-sm">Ask</button>
        {ragAnswer && (
          <div className="text-sm space-y-2">
            <div className="whitespace-pre-wrap bg-slate-50 p-3 rounded">{ragAnswer.answer}</div>
            {ragAnswer.sources?.length > 0 && (
              <div className="text-xs text-slate-500">Sources: {ragAnswer.sources.map((s: any) => s.complaintNumber || s.complaintId).join(', ')}</div>
            )}
          </div>
        )}
      </section>
    </div>
  )
}
