
import os
from dotenv import load_dotenv

load_dotenv()


class Settings:

    APP_NAME = os.getenv("APP_NAME", "ai-agentic")
    APP_HOST = os.getenv("APP_HOST", "0.0.0.0")
    APP_PORT = int(os.getenv("APP_PORT", "8085"))

    GROQ_API_KEY = os.getenv("GROQ_API_KEY")
    BASE_URL_AI = os.getenv(
        "BASE_URL_AI",
        "https://api.groq.com/openai/v1"
    )
    MODEL_NAME = os.getenv(
        "MODEL_NAME",
        "openai/gpt-oss-120b"
    )

    MCP_SERVERS = {
        "order-server": {
            "transport": "http",
            "url": os.getenv(
                "ORDER_MCP_URL",
                "http://localhost:8082/mcp"
            )
        },
        "market-server": {
            "transport": "http",
            "url": os.getenv(
                "MARKET_MCP_URL",
                "http://localhost:8083/mcp"
            )
        },
        "user-server": {
            "transport": "http",
            "url": os.getenv(
                "USER_MCP_URL",
                "http://localhost:8081/mcp"
            )
        },
        "portfolio-server": {
            "transport": "http",
            "url": os.getenv(
                "PORTFOLIO_MCP_URL",
                "http://localhost:8084/mcp"
            )
        }
    }


settings = Settings()
