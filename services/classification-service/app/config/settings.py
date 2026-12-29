from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):

    service_name: str = "classification-service"

    model_dir: str = "app/model"

    model_version_expected: str = "1.0.0"

    confidence_threshold: float = 0.55

    fallback_enabled: bool = True

    kafka_bootstrap_servers: str = "localhost:9092"

    kafka_topic_in: str = "alerts.enriched"

    kafka_topic_out: str = "alerts.classified"

    kafka_consumer_group: str = "classification-service-group"

    api_host: str = "0.0.0.0"

    api_port: int = 8000

    grpc_host: str = "0.0.0.0"

    grpc_port: int = 50051

    model_config = SettingsConfigDict(
        env_file=".env",
        env_prefix="CLASSIFICATION_",
        extra="ignore"
    )


settings = Settings()