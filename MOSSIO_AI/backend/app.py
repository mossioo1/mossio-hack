import os
import logging
from typing import Literal
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from google import genai
from google.genai import types

logging.basicConfig(level=os.getenv("LOG_LEVEL", "INFO"))
logger = logging.getLogger("mossio")
app = FastAPI(title="MOSSIO AI API", version="0.1.3")

class ChatTurn(BaseModel):
    role: Literal["user", "model"]
    text: str = Field(min_length=1, max_length=12000)

class ChatRequest(BaseModel):
    message: str = Field(min_length=1, max_length=12000)
    history: list[ChatTurn] = Field(default_factory=list, max_length=20)

class ChatResponse(BaseModel):
    reply: str

@app.get("/")
@app.get("/health")
def health():
    return {"status": "ok", "service": "MOSSIO AI", "version": app.version}

@app.post("/chat", response_model=ChatResponse)
def chat(payload: ChatRequest):
    api_key = os.getenv("GEMINI_API_KEY")
    if not api_key:
        raise HTTPException(status_code=503, detail="کلید Gemini هنوز روی سرور تنظیم نشده است.")
    contents = [
        types.Content(role=turn.role, parts=[types.Part(text=turn.text)])
        for turn in payload.history[-20:]
    ]
    contents.append(types.Content(role="user", parts=[types.Part(text=payload.message)]))
    try:
        client = genai.Client(api_key=api_key)
        response = client.models.generate_content(
            model=os.getenv("GEMINI_MODEL", "gemini-3.8-flash"),
            contents=contents,
            config=types.GenerateContentConfig(system_instruction=(
                "You are MOSSIO AI, a helpful, accurate and safe assistant. "
                "Reply in the user's language. Be clear and honest about uncertainty."
            )),
        )
        answer = (response.text or "").strip()
        if not answer:
            raise HTTPException(status_code=502, detail="مدل پاسخی برنگرداند.")
        return ChatResponse(reply=answer)
    except HTTPException:
        raise
    except Exception:
        logger.exception("Gemini request failed")
        raise HTTPException(status_code=502, detail="ارتباط با سرویس Gemini ناموفق بود.")
