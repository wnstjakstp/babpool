"""F19 AI 후기 요약. 스프링(SummaryService)이 신뢰도 높은 후기 30개를 보내면 요약 JSON을 돌려준다."""
from collections import Counter
from pathlib import Path

from fastapi import APIRouter, HTTPException

from .. import llm
from ..config import settings
from ..schemas import SummaryOut, SummaryRequest, SummaryResponse

router = APIRouter(prefix="/ai", tags=["summary"])
PROMPT = (Path(__file__).parent.parent / "prompts" / "summary.txt").read_text(encoding="utf-8")


def _user_text(req: SummaryRequest) -> str:
    lines = [f"가게: {req.restaurant_name}", "후기 목록 (Lv 이 높을수록 믿을 만한 작성자):"]
    lines += [f"- [Lv{r.trust_level}, 별점 {r.rating:.1f}] {r.content[:500]}" for r in req.reviews]
    return "\n".join(lines)


def _mock(req: SummaryRequest) -> SummaryOut:
    """GMS 키가 없을 때: 자주 나온 문장을 세어 흉내만 낸다 (화면·연동 테스트용)."""
    sentences = Counter(s.strip() for r in req.reviews for s in r.content.replace("!", ".").split(".") if len(s.strip()) > 5)
    common = [f"{s} ({n}명)" for s, n in sentences.most_common(3)]
    avg = sum(r.rating for r in req.reviews) / len(req.reviews)
    return SummaryOut(one_line=(common[0].split(" (")[0] if common else "후기를 요약했어요")[:40],
                      pros=common[:2], cons=[] if avg >= 3.5 else ["평가가 엇갈려요"],
                      menus=[], keywords=["#테스트요약"])


@router.post("/summary", response_model=SummaryResponse, response_model_by_alias=True)
def summarize(req: SummaryRequest):
    if settings.mock:
        out, model = _mock(req), "mock"
    else:
        try:
            out, model = llm.chat_json(PROMPT, _user_text(req), SummaryOut), settings.llm_model
        except llm.LlmError as e:
            raise HTTPException(status_code=503, detail=f"AI_UNAVAILABLE: {e}")
    return SummaryResponse(**out.model_dump(), model=model, based_review_count=len(req.reviews))
