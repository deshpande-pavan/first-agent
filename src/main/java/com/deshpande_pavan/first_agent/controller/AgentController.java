package com.deshpande_pavan.first_agent.controller;

import com.deshpande_pavan.first_agent.response.AgentResponse;
import com.deshpande_pavan.first_agent.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class AgentController {

    private final ChatClient simpleChatClient;
    private final ChatClient agentChatClient;
    private final ChatClient weatherChatClient;

    public AgentController(@Qualifier("simpleChatClient") ChatClient simpleChatClient,
                           @Qualifier("agentChatClient") ChatClient agentChatClient,
                           @Qualifier("weatherChatClient")ChatClient weatherChatClient) {
        this.simpleChatClient = simpleChatClient;
        this.agentChatClient = agentChatClient;
        this.weatherChatClient = weatherChatClient;
    }

    @GetMapping("/query")
    public AgentResponse query(@RequestParam String query) {
        log.info("Received request for query: {}", query);
        String response = simpleChatClient.prompt()
                .user(query)
                .call().content();
        return new AgentResponse(response);
    }

    @GetMapping("/chat")
    public AgentResponse chat(@RequestParam String query,
                              @RequestParam String conversationId) {
        log.info("Received request for chat: {}", query);
        String response = agentChatClient.prompt()
                .user(query)
                .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))
                .call().content();
        return new AgentResponse(response);
    }

    @GetMapping("/weather")
    public AgentResponse weather(@RequestParam String query) {
        log.info("Received request for weather: {}", query);
        String response = weatherChatClient.prompt()
                .user(query)
                .call().content();
        return new AgentResponse(response);
    }


}
