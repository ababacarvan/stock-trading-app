
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.config.settings import settings
from app.api.routes import router
from app.mcp.mcp_client import mcp_client
from app.agents.stock_agent import StockAIAgent


@asynccontextmanager
async def lifespan(app: FastAPI):

    print("Starting Stock AI Agent...")

    if not settings.GROQ_API_KEY:
        raise RuntimeError("GROQ_API_KEY is missing")

    # Connect to MCP servers and retrieve tools
    tools = await mcp_client.get_tools()

    # Initialize AI Agent
    app.state.stock_agent = StockAIAgent(tools)

    print("Stock AI Agent started successfully!")

    yield

    print("Stopping Stock AI Agent...")


app = FastAPI(
    title="Stock Trading AI Service",
    description="AI Agent for Stock Trading Application",
    version="1.0.0",
    lifespan=lifespan
)


app.include_router(router)


@app.get("/health")
async def health():

    return {
        "service": settings.APP_NAME,
        "status": "UP"
    }
