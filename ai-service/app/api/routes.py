
from fastapi import APIRouter, Request, HTTPException
from app.schemas.chat import ChatRequest, ChatResponse

router = APIRouter(prefix="/ai", tags=["AI Assistant"])


@router.post("/chat", response_model=ChatResponse)
async def chat(request: Request, body: ChatRequest):

    try:
        agent = request.app.state.stock_agent

        response = await agent.chat(body.query)

        if not isinstance(response, str):
            response = str(response)

        return ChatResponse(response=response)

    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=f"Erreur lors de la communication avec l'agent IA : {str(e)}"
        )


@router.get("/chat")
async def chat_get(request: Request, query: str = "Bonjour"):

    try:
        agent = request.app.state.stock_agent
        response = await agent.chat(query)

        return {"response": response}

    except Exception as e:
        raise HTTPException(
            status_code=500,
            detail=str(e)
        )
