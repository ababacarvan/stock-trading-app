
from langchain_mcp_adapters.client import MultiServerMCPClient

from app.config.settings import settings


class MCPClient:

    def __init__(self):
        self.client = MultiServerMCPClient(
            settings.MCP_SERVERS
        )

    async def get_tools(self):
        tools = await self.client.get_tools()

        print(f"Nombre d'outils MCP récupérés : {len(tools)}")

        for tool in tools:
            print(f"Tool disponible : {tool.name}")

        return tools


mcp_client = MCPClient()
