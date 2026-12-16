# Corruption Tracker – Frontend (Phase 16)

## Stack
React 18 + Vite + TypeScript + Tailwind + TanStack Query + Axios + Recharts

## Setup
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open http://localhost:5173

`VITE_API_BASE_URL` should point to API Gateway (default `http://localhost:8080`).

## Features wired to backend
- Auth login/register → Auth Service via Gateway
- My complaints / create / detail → Complaint Service
- Notifications → Notification Service
- Analytics dashboard → Analytics Service
- AI classify + RAG ask → AI Service / RAG Service

## Roles
Navigation shows staff tools when role is ADMIN, INVESTIGATOR, AUDITOR or OFFICER.
Backend remains the authority for authorization.
