# MOSSIO AI 0.1

Android client + Cloudflare Worker backend for Gemini.

## Backend deployment
Worker name: `mossio-ai-api`
Endpoint: `https://mossio-ai-api.nazgolfarokhi2.workers.dev`

Set a Worker secret named `GEMINI_API_KEY` in Cloudflare Dashboard:
Workers & Pages → mossio-ai-api → Settings → Variables and Secrets → Add → Secret.
Never put the Gemini key in the Android app or commit it to GitHub.

The Worker exposes:
- `GET /health`
- `POST /chat` with JSON `{ "message": "...", "history": [] }`

The backend uses Gemini 2.5 Flash. The Android app connects over HTTPS.
