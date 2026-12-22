"""스프링 ↔ FastAPI 사이에 주고받는 JSON 모양 (Pydantic). 필드 이름은 스프링과 같게 camelCase."""
from pydantic import BaseModel, ConfigDict, Field
from pydantic.alias_generators import to_camel


class Camel(BaseModel):
    model_config = ConfigDict(alias_generator=to_camel, populate_by_name=True)


# ---------- 후기 요약 ----------
class ReviewIn(Camel):
    trust_level: int = Field(1, ge=1, le=5)
    rating: float = Field(..., ge=1, le=5)
    content: str


class SummaryRequest(Camel):
    restaurant_name: str = ""
    reviews: list[ReviewIn] = Field(..., min_length=1)


class SummaryOut(Camel):
    """LLM이 반드시 지켜야 하는 출력 형식. 어기면 llm.chat_json 이 다시 요청한다."""
    one_line: str = Field(..., max_length=80)
    pros: list[str] = Field(default_factory=list, max_length=3)
    cons: list[str] = Field(default_factory=list, max_length=3)
    menus: list[str] = Field(default_factory=list, max_length=5)
    keywords: list[str] = Field(default_factory=list, max_length=5)


class SummaryResponse(SummaryOut):
    model: str
    based_review_count: int


# ---------- 챗봇 ----------
class ChatTurn(Camel):
    role: str  # USER | ASSISTANT
    content: str


class ParseRequest(Camel):
    message: str
    history: list[ChatTurn] = Field(default_factory=list)
    districts: list[str] = Field(default_factory=list)   # DB에 있는 구 이름 목록 (이 중에서만 고르게)
    categories: list[str] = Field(default_factory=list)


class ParseResponse(Camel):
    """질문에서 뽑은 검색 조건. 스프링이 이 조건으로 SQL 후보를 좁힌다."""
    district: str | None = None
    category: str | None = None
    max_price: int | None = Field(None, ge=1, le=4)
    keywords: list[str] = Field(default_factory=list, max_length=5)
    near_me: bool = False


class Candidate(Camel):
    restaurant_id: int
    doc: str                    # 가게 정보 + 밥풀 점수 + AI 요약을 합친 문단 (스프링이 DB로 만든다)
    score: float | None = None  # 밥풀 점수 (weighted_score)
    collecting: bool = False    # 평가 수집 중


class AnswerRequest(Camel):
    message: str
    history: list[ChatTurn] = Field(default_factory=list)
    candidates: list[Candidate] = Field(default_factory=list)
    top_k: int = Field(5, ge=1, le=10)


class Recommendation(Camel):
    restaurant_id: int
    reason: str = Field(..., max_length=60)


class AnswerOut(Camel):
    answer: str
    recommendations: list[Recommendation] = Field(default_factory=list, max_length=5)


class AnswerResponse(AnswerOut):
    ranked_ids: list[int]  # 의미 검색 + 점수로 고른 상위 후보 (디버깅·발표용)
    model: str
