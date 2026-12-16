# Phase 11 – AI Complaint Classification

## Port
8087

## Endpoint
`POST /api/ai/classify` (JWT required)

Request:
```json
{ "title": "...", "description": "..." }
```

Response:
```json
{
  "category": "BRIBERY",
  "priority": "HIGH",
  "confidence": 0.91,
  "summary": "...",
  "reasoning": "...",
  "aiGenerated": true,
  "model": "gemini-2.0-flash"
}
```

## Important
- AI is **decision-support only**
- Does **not** finalize complaint status or legal decisions
- Officers can override category/priority
- Without `GEMINI_API_KEY`, a safe rule-based fallback is used

## Categories / Priorities
Same enums as Complaint Service only – no invented values.
