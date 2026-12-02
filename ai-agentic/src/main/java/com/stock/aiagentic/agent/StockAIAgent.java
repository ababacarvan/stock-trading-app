package com.stock.aiagentic.agent;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

@Component
public class StockAIAgent {
    private ChatClient chatClient;

    public StockAIAgent(ChatClient.Builder chatClient, ToolCallbackProvider tools) {
        this.chatClient = chatClient
                .defaultTools(tools)
                .build();
    }
    public String chat(String query){
        return chatClient.prompt().user(query).call().content();
    }
}
