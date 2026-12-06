import os
from dataclasses import dataclass


@dataclass(frozen=True)
class Config:
    host: str = "0.0.0.0"
    port: int = 8000


def load_config():
    host = os.environ.get("TASK_API_HOST", "0.0.0.0")
    try:
        port = int(os.environ.get("TASK_API_PORT", "8000"))
    except ValueError as error:
        raise ValueError("TASK_API_PORT must be an integer") from error
    if not 1 <= port <= 65535:
        raise ValueError("TASK_API_PORT must be between 1 and 65535")
    return Config(host=host, port=port)
