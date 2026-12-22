"""밥풀 AI 서버 (FastAPI). 스프링 백엔드만 이 서버를 부른다. 브라우저가 직접 부르지 않는다."""
import logging

from fastapi import FastAPI

from .config import settings
from .routers import chat, summary

logging.basicConfig(level=logging.INFO)
app = FastAPI(title="밥풀 AI 서버", version="1.0.0",
              description="후기 요약(F19)과 RAG 맛집 챗봇(F20). SSAFY GMS(OpenAI 호환)를 호출한다.")
app.include_router(summary.router)
app.include_router(chat.router)


@app.get("/health")
def health():
    return {"status": "ok", "mode": "mock" if settings.mock else "gms", "model": settings.llm_model}
