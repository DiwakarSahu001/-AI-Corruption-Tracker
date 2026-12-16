export function AboutPage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-12 prose">
      <h1>About Corruption Tracker</h1>
      <p>Corruption Tracker is a microservices-based platform that enables citizens to report suspected corruption and helps authorized officers investigate cases with auditability and AI decision-support.</p>
    </div>
  )
}

export function HowItWorksPage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-12">
      <h1 className="text-2xl font-bold mb-4">How it works</h1>
      <ol className="list-decimal pl-5 space-y-3 text-slate-700">
        <li>Register and sign in securely.</li>
        <li>Submit a complaint with details and optional evidence.</li>
        <li>Track status and respond to information requests.</li>
        <li>Authorized officers investigate; AI assists but does not decide guilt.</li>
      </ol>
    </div>
  )
}

export function FaqsPage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-12 space-y-4">
      <h1 className="text-2xl font-bold">FAQs</h1>
      <div className="bg-white border rounded-lg p-4">
        <div className="font-medium">Is my report public?</div>
        <p className="text-sm text-slate-600 mt-1">Access is controlled. Only authorized roles see investigation details according to policy.</p>
      </div>
      <div className="bg-white border rounded-lg p-4">
        <div className="font-medium">Does AI decide cases?</div>
        <p className="text-sm text-slate-600 mt-1">No. AI provides classification, similarity and RAG assistance. Humans review and decide.</p>
      </div>
    </div>
  )
}

export function ContactPage() {
  return (
    <div className="max-w-3xl mx-auto px-4 py-12">
      <h1 className="text-2xl font-bold mb-2">Contact</h1>
      <p className="text-slate-600">For platform support, contact your administering authority. This UI does not collect emergency reports.</p>
    </div>
  )
}
