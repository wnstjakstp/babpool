"""SSAFY GMS(OpenAI 호환) 호출을 한 곳에 모은 모듈.

- chat_json : system/user 메시지를 보내고 JSON 응답을 Pydantic 모델로 검증해서 돌려준다.
              형식이 틀리면 오류 내용을 알려주고 한 번 더 요청한다(구조화 출력 검증).
- embed     : 문장 여러 개를 벡터로 바꾼다. 같은 문장은 메모리 캐시에서 꺼낸다.
"""
import hashlib
import json
import logging
from functools import lru_cache
from typing import TypeVar

import numpy as np
from openai import OpenAI
from pydantic import BaseModel, ValidationError

from .config import settings

log = logging.getLogger("bappool-ai")
T = TypeVar("T", bound=BaseModel)


class LlmError(Exception):
    pass


@lru_cache
def client() -> OpenAI:
    return OpenAI(api_key=settings.gms_key, base_url=settings.gms_base_url, timeout=settings.timeout_seconds)


def chat_json(system: str, user: str, schema: type[T], temperature: float = 0.2) -> T:
    messages = [{"role": "system", "content": system}, {"role": "user", "content": user}]
    for attempt in range(2):
        try:
            res = client().chat.completions.create(
                model=settings.llm_model,
                temperature=temperature,
                response_format={"type": "json_object"},
                messages=messages,
            )
            text = res.choices[0].message.content or "{}"
            return schema.model_validate(json.loads(text))
        except (json.JSONDecodeError, ValidationError) as e:
            log.warning("LLM 응답 형식 오류 (시도 %d): %s", attempt + 1, e)
            messages.append({"role": "user", "content": f"방금 답이 JSON 형식에 맞지 않았어: {e}. 지정한 JSON 형식으로만 다시 답해."})
        except Exception as e:  # 네트워크·인증·타임아웃
            log.warning("LLM 호출 실패: %s", e)
            raise LlmError(str(e)) from e
    raise LlmError("LLM 응답을 해석하지 못했습니다")


_emb_cache: dict[str, np.ndarray] = {}


def embed(texts: list[str]) -> list[np.ndarray]:
    keys = [hashlib.sha1(t.encode()).hexdigest() for t in texts]
    todo = [(k, t) for k, t in zip(keys, texts) if k not in _emb_cache]
    if todo:
        try:
            res = client().embeddings.create(model=settings.embedding_model, input=[t for _, t in todo])
        except Exception as e:
            raise LlmError(str(e)) from e
        for (k, _), d in zip(todo, res.data):
            v = np.asarray(d.embedding, dtype=np.float32)
            _emb_cache[k] = v / (np.linalg.norm(v) or 1.0)
    return [_emb_cache[k] for k in keys]


def cosine(a: np.ndarray, b: np.ndarray) -> float:
    return float(np.dot(a, b))  # embed()에서 이미 정규화했으므로 내적 = 코사인 유사도
