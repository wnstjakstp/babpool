"""pytest 로 실행: GMS 키 없이(mock) 전체 흐름이 돌아가는지, LLM 모드의 검증 로직이 맞는지 확인."""
import numpy as np
from fastapi.testclient import TestClient

from app import llm
from app.config import settings
from app.main import app
from app.schemas import AnswerOut, ParseResponse, Recommendation, SummaryOut

c = TestClient(app)
REVIEWS = [{"trustLevel": 5, "rating": 4.5, "content": "튀김이 바삭하고 기름지지 않아요. 웨이팅이 있어요."},
           {"trustLevel": 2, "rating": 5.0, "content": "튀김이 바삭하고 기름지지 않아요. 친절해요."}]
CANDS = [{"restaurantId": 1, "doc": "스시 하루 강남 · 강남구 · 일식\n밥풀 점수 4.21 · 혼밥 좋음", "score": 4.21},
         {"restaurantId": 2, "doc": "을지 돈카츠 · 강남구 · 일식\n밥풀 점수 4.05", "score": 4.05},
         {"restaurantId": 3, "doc": "새 가게 · 강남구 · 일식\n평가 수집 중", "score": 4.9, "collecting": True}]


def test_health():
    assert c.get("/health").json()["status"] == "ok"


def test_summary_mock():
    settings.gms_key = ""
    r = c.post("/ai/summary", json={"restaurantName": "스시 하루", "reviews": REVIEWS}).json()
    assert r["model"] == "mock" and r["basedReviewCount"] == 2 and "oneLine" in r


def test_parse_mock_maps_station_to_gu():
    settings.gms_key = ""
    r = c.post("/ai/chat/parse", json={"message": "강남역 근처 혼밥 일식 1만원대", "districts": ["강남구", "마포구"], "categories": ["한식", "일식"]}).json()
    assert r == {"district": "강남구", "category": "일식", "maxPrice": 1, "keywords": ["혼밥"], "nearMe": True}


def test_answer_mock_only_candidates():
    settings.gms_key = ""
    r = c.post("/ai/chat/answer", json={"message": "혼밥 일식", "candidates": CANDS}).json()
    assert r["recommendations"] and all(x["restaurantId"] in (1, 2, 3) for x in r["recommendations"])


def test_answer_empty():
    r = c.post("/ai/chat/answer", json={"message": "아무거나", "candidates": []}).json()
    assert r["recommendations"] == []


def test_llm_mode_drops_hallucinated_ids(monkeypatch):
    settings.gms_key = "test"
    monkeypatch.setattr(llm, "embed", lambda texts: [np.ones(3) / np.sqrt(3) for _ in texts])
    monkeypatch.setattr(llm, "chat_json", lambda s, u, schema, temperature=0.2: AnswerOut(
        answer="골랐어요", recommendations=[Recommendation(restaurant_id=1, reason="좋아요"), Recommendation(restaurant_id=999, reason="없는 가게")]))
    r = c.post("/ai/chat/answer", json={"message": "일식", "candidates": CANDS}).json()
    assert [x["restaurantId"] for x in r["recommendations"]] == [1]
    assert r["rankedIds"][-1] == 3  # 평가 수집 중은 ×0.8 이라 점수가 높아도 뒤로
    settings.gms_key = ""


def test_llm_mode_parse_rejects_unknown_names(monkeypatch):
    settings.gms_key = "test"
    monkeypatch.setattr(llm, "chat_json", lambda s, u, schema, temperature=0.2: ParseResponse(district="판교구", category="일식"))
    r = c.post("/ai/chat/parse", json={"message": "판교 일식", "districts": ["강남구"], "categories": ["일식"]}).json()
    assert r["district"] is None and r["category"] == "일식"
    settings.gms_key = ""


def test_llm_mode_summary(monkeypatch):
    settings.gms_key = "test"
    monkeypatch.setattr(llm, "chat_json", lambda s, u, schema, temperature=0.2: SummaryOut(one_line="바삭한 튀김", pros=["튀김 (2명)"]))
    r = c.post("/ai/summary", json={"reviews": REVIEWS}).json()
    assert r["oneLine"] == "바삭한 튀김" and r["model"] == settings.llm_model
    settings.gms_key = ""
