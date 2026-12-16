import { Routes, Route, Navigate } from 'react-router-dom'
import PublicLayout from '@/components/layout/PublicLayout'
import AppLayout from '@/components/layout/AppLayout'
import HomePage from '@/pages/public/HomePage'
import LoginPage from '@/pages/public/LoginPage'
import RegisterPage from '@/pages/public/RegisterPage'
import { AboutPage, HowItWorksPage, FaqsPage, ContactPage } from '@/pages/public/StaticPages'
import DashboardPage from '@/pages/citizen/DashboardPage'
import ComplaintsPage from '@/pages/citizen/ComplaintsPage'
import NewComplaintPage from '@/pages/citizen/NewComplaintPage'
import ComplaintDetailPage from '@/pages/citizen/ComplaintDetailPage'
import NotificationsPage from '@/pages/citizen/NotificationsPage'
import ProfilePage from '@/pages/citizen/ProfilePage'
import AnalyticsPage from '@/pages/admin/AnalyticsPage'
import AiToolsPage from '@/pages/admin/AiToolsPage'

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/about" element={<AboutPage />} />
        <Route path="/how-it-works" element={<HowItWorksPage />} />
        <Route path="/faqs" element={<FaqsPage />} />
        <Route path="/contact" element={<ContactPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      <Route path="/app" element={<AppLayout />}>
        <Route index element={<DashboardPage />} />
        <Route path="complaints" element={<ComplaintsPage />} />
        <Route path="complaints/new" element={<NewComplaintPage />} />
        <Route path="complaints/:id" element={<ComplaintDetailPage />} />
        <Route path="notifications" element={<NotificationsPage />} />
        <Route path="profile" element={<ProfilePage />} />
        <Route path="analytics" element={<AnalyticsPage />} />
        <Route path="ai" element={<AiToolsPage />} />
        <Route path="duplicates" element={<div className="text-slate-600">Use backend APIs under /api/duplicates for review workflows. UI list can be extended here.</div>} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
