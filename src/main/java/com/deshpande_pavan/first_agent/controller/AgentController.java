package com.deshpande_pavan.first_agent.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AgentController {

private final ChatClient simpleChatClient;
    public AgentController(ChatClient simpleChatClient) {
        this.simpleChatClient = simpleChatClient;
    }

    @GetMapping("/query")
    public String query(@RequestParam String query) {
        return simpleChatClient.prompt()
                .user(query)
                .call().content();
    }
}
