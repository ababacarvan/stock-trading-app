
from pydantic import BaseModel, Field


class ChatRequest(BaseModel):
    query: str = Field(
        ...,
        min_length=1,
        description="Question posée à l'assistant IA"
    )


class ChatResponse(BaseModel):
    response: str
