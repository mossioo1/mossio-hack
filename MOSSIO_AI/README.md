# MOSSIO AI 0.1.3

Android-first Persian chat client (Kotlin + Jetpack Compose) with a FastAPI backend for Google Gemini.

## Build APK automatically
The workflow at `.github/workflows/mossio-ai-android.yml` builds a debug APK on changes to this project or when manually dispatched. Download the APK from the completed GitHub Actions run under **Artifacts**.

## Backend
Python 3.10+:
```bash
cd MOSSIO_AI/backend
python -m venv .venv
# activate the environment, then:
pip install -r requirements.txt
```
Set `GEMINI_API_KEY` in the backend process environment only. Never put the key in Android code or commit it.
```bash
uvicorn app:app --host 0.0.0.0 --port 8000
```
Health check: `/health`.

## Android connection
The default `BASE_URL` is Android Emulator host routing (`10.0.2.2`). For a physical phone, change it to the computer's private LAN IP and keep both devices on the same trusted Wi-Fi.

This is a development prototype. Before public deployment, add authentication, per-user quotas, rate limiting, HTTPS, and persistent storage. The current workflow creates a debug APK, not a Play Store release.
