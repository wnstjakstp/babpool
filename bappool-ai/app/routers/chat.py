"""F20 RAG 맛집 챗봇. DB는 스프링이 갖고 있으므로 FastAPI는 LLM이 필요한 두 단계만 맡는다.

  ① POST /ai/chat/parse  : 질문 → 검색 조건(구·카테고리·가격·키워드)        ← LLM
     (스프링) 조건으로 SQL 후보 40곳 조회 + 가게 문단(doc) 만들기
  ② POST /ai/chat/answer : 후보 → 의미 검색·점수로 상위 5곳 → 추천 답변     ← 임베딩 + LLM
     (스프링) 추천 id가 후보 안에 있는지 확인, 점수·가격은 DB 값으로 채워 화면에 보냄 (N12)
"""
import re
from pathlib import Path

from fastapi import APIRouter, HTTPException

from .. import llm
from ..config import settings
from ..schemas import AnswerOut, AnswerRequest, AnswerResponse, Candidate, ParseRequest, ParseResponse, Recommendation

router = APIRouter(prefix="/ai/chat", tags=["chat"])
P = Path(__file__).parent.parent / "prompts"
PARSE_PROMPT = (P / "chat_parse.txt").read_text(encoding="utf-8")
ANSWER_PROMPT = (P / "chat_answer.txt").read_text(encoding="utf-8")

# 역·동네 이름 → 구 (mock 모드와 LLM 보정에 사용)
PLACE_TO_GU = {"강남역": "강남구", "역삼": "강남구", "선릉": "강남구", "신논현": "강남구", "홍대": "마포구", "합정": "마포구",
               "연남": "마포구", "성수": "성동구", "잠실": "송파구", "여의도": "영등포구", "신촌": "서대문구", "이태원": "용산구",
               "종로": "종로구", "명동": "중구", "건대": "광진구", "서울대입구": "관악구", "신림": "관악구"}
PRICE_WORDS = [(r"1\s*만|만\s*원\s*이하|저렴|싼", 1), (r"2\s*만", 2), (r"3\s*만|4\s*만", 3)]
KEYWORDS = ["혼밥", "데이트", "조용", "가성비", "회식", "웨이팅", "분위기", "주차", "늦게", "브런치", "모임"]


def _history_text(req) -> str:
    return "\n".join(f"{t.role}: {t.content}" for t in req.history[-6:])


# ---------------- ① 조건 추출 ----------------
def _mock_parse(req: ParseRequest) -> ParseResponse:
    text = " ".join([t.content for t in req.history[-6:] if t.role == "USER"] + [req.message])
    district = next((d for d in req.districts if d in text or d.rstrip("구") in text), None)
    district = district or next((g for p, g in PLACE_TO_GU.items() if p in text and g in req.districts), None)
    category = next((c for c in req.categories if c in text), None)
    price = next((v for pat, v in PRICE_WORDS if re.search(pat, text)), None)
    return ParseResponse(district=district, category=category, max_price=price,
                         keywords=[k for k in KEYWORDS if k in text][:5],
                         near_me=any(w in text for w in ["내 주변", "근처", "가까운"]))


@router.post("/parse", response_model=ParseResponse, response_model_by_alias=True)
def parse(req: ParseRequest):
    if settings.mock:
        return _mock_parse(req)
    user = f"구 목록: {', '.join(req.districts)}\n카테고리 목록: {', '.join(req.categories)}\n\n앞 대화:\n{_history_text(req)}\n\n질문: {req.message}"
    try:
        out = llm.chat_json(PARSE_PROMPT, user, ParseResponse, temperature=0)
    except llm.LlmError as e:
        raise HTTPException(status_code=503, detail=f"AI_UNAVAILABLE: {e}")
    # LLM이 목록에 없는 이름을 만들면 버린다 (스프링 SQL이 엉뚱한 값을 받지 않게)
    if out.district not in req.districts:
        out.district = None
    if out.category not in req.categories:
        out.category = None
    return out


# ---------------- ② 순위 + 답변 ----------------
def _rank(req: AnswerRequest) -> list[tuple[Candidate, float]]:
    """최종 = 0.6 × 유사도 + 0.4 × (밥풀 점수 − 1) ÷ 4, 평가 수집 중이면 × 0.8"""
    if not req.candidates:
        return []
    if settings.mock:
        words = set(re.findall(r"[가-힣A-Za-z]{2,}", req.message))
        sims = [len(words & set(re.findall(r"[가-힣A-Za-z]{2,}", c.doc))) / (len(words) or 1) for c in req.candidates]
    else:
        vecs = llm.embed([req.message] + [c.doc for c in req.candidates])
        sims = [llm.cosine(vecs[0], v) for v in vecs[1:]]
    ranked = []
    for c, sim in zip(req.candidates, sims):
        s = 0.6 * sim + 0.4 * ((c.score or 3.0) - 1) / 4
        ranked.append((c, s * (0.8 if c.collecting else 1.0)))
    ranked.sort(key=lambda x: x[1], reverse=True)
    return ranked[: req.top_k]


@router.post("/answer", response_model=AnswerResponse, response_model_by_alias=True)
def answer(req: AnswerRequest):
    try:
        top = _rank(req)
    except llm.LlmError as e:
        raise HTTPException(status_code=503, detail=f"AI_UNAVAILABLE: {e}")
    ids = [c.restaurant_id for c, _ in top]
    if not top:
        return AnswerResponse(answer="조건에 맞는 가게를 찾지 못했어요. 지역이나 음식 종류를 바꿔서 물어봐 주세요.",
                              recommendations=[], ranked_ids=[], model="none")
    if settings.mock:
        out = AnswerOut(answer=f"조건에 맞는 곳 중 밥풀 점수가 높은 {min(3, len(top))}곳을 골랐어요.",
                        recommendations=[Recommendation(restaurant_id=c.restaurant_id, reason=c.doc.split("\n")[0][:30]) for c, _ in top[:3]])
        model = "mock"
    else:
        docs = "\n\n".join(f"[restaurantId={c.restaurant_id}]\n{c.doc}" for c, _ in top)
        user = f"앞 대화:\n{_history_text(req)}\n\n질문: {req.message}\n\n후보 가게:\n{docs}"
        try:
            out = llm.chat_json(ANSWER_PROMPT, user, AnswerOut, temperature=0.3)
        except llm.LlmError as e:
            raise HTTPException(status_code=503, detail=f"AI_UNAVAILABLE: {e}")
        model = settings.llm_model
    # 후보에 없는 id는 버린다 (환각 방지). 최종 확인은 스프링에서 한 번 더 한다.
    out.recommendations = [r for r in out.recommendations if r.restaurant_id in ids][:3]
    return AnswerResponse(**out.model_dump(), ranked_ids=ids, model=model)
