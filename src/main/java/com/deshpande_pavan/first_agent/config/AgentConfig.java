package com.deshpande_pavan.first_agent.config;

import com.deshpande_pavan.first_agent.advisors.TokenCountAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class AgentConfig {

    @Bean
    public ChatClient simpleChatClient(ChatClient.Builder chatClientBuilder) {
        log.info("Building ChatClient with no tools and no memory");
        return chatClientBuilder
                .defaultSystem("You are a concise and accurate assistant. Answer directly without unnecessary elaboration.")
                .defaultAdvisors(new TokenCountAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }

}
