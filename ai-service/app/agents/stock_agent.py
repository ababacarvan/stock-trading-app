
from langchain_openai import ChatOpenAI
from langchain.agents import create_agent

from app.config.settings import settings


class StockAIAgent:

    def __init__(self, tools):

        self.llm = ChatOpenAI(
            model=settings.MODEL_NAME,
            api_key=settings.GROQ_API_KEY,
            base_url=settings.BASE_URL_AI,
            temperature=0,
            use_responses_api=False
        )

        self.agent = create_agent(
            model=self.llm,
            tools=tools,
            system_prompt="""
            Tu es un assistant intelligent spécialisé
            dans le trading boursier et la gestion de portefeuille.

            Tes responsabilités :

            1. Aider les utilisateurs à comprendre le marché.
            2. Consulter les données boursières disponibles.
            3. Analyser les portefeuilles.
            4. Consulter les informations des utilisateurs.
            5. Aider à consulter et gérer les ordres de trading.

            Règles importantes :

            - Utilise les outils MCP pour obtenir les données réelles.
            - Ne fabrique jamais de prix, de soldes ou de transactions.
            - Explique clairement les résultats.
            - Avant toute opération financière, vérifie les
              autorisations et les validations nécessaires.
            - Ne prétends jamais avoir exécuté une opération
              si l'outil MCP ne confirme pas son succès.
            - Réponds toujours en français si l'utilisateur
              écrit en français.
            """
        )

    async def chat(self, query: str):

        response = await self.agent.ainvoke({
            "messages": [
                {
                    "role": "user",
                    "content": query
                }
            ]
        })

        messages = response.get("messages", [])

        if not messages:
            return "Aucune réponse générée."

        return messages[-1].content
