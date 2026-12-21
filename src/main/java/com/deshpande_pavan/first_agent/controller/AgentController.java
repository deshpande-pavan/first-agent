package com.deshpande_pavan.first_agent.controller;

import com.deshpande_pavan.first_agent.response.AgentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class AgentController {

    private final ChatClient simpleChatClient;

    public AgentController(@Qualifier("simpleChatClient") ChatClient simpleChatClient) {
        this.simpleChatClient = simpleChatClient;
    }

    @GetMapping("/query")
    public AgentResponse query(@RequestParam String query) {
        log.info("Received request for query: {}", query);
        String response = simpleChatClient.prompt()
                .user(query)
                .call().content();
        return new AgentResponse(response);
    }


}
