from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """환경변수(.env)에서 읽는 설정. 키는 코드에 쓰지 않는다."""
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    gms_key: str = ""
    gms_base_url: str = "https://gms.ssafy.io/gmsapi/api.openai.com/v1"
    llm_model: str = "gpt-4.1-mini"
    embedding_model: str = "text-embedding-3-small"
    timeout_seconds: float = 25.0

    @property
    def mock(self) -> bool:
        """GMS 키가 없으면 LLM 대신 규칙 기반으로 답한다 (개발·테스트용)."""
        return not self.gms_key


settings = Settings()
