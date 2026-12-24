package com.deshpande_pavan.first_agent.config;

import com.deshpande_pavan.first_agent.advisors.TokenCountAdvisor;
import com.deshpande_pavan.first_agent.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.ArrayList;
import java.util.List;

@Configuration
@Slf4j
public class AgentConfig {

    @Bean
    @Primary
    public ChatClient simpleChatClient(ChatClient.Builder chatClientBuilder) {
        log.info("Building ChatClient with no tools and no memory");
        return chatClientBuilder
                .defaultSystem("""
                            You are a concise and accurate assistant. Answer directly without unnecessary elaboration.
                        """)
                .defaultAdvisors(new TokenCountAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    public ChatClient weatherChatClient(ChatClient.Builder chatClientBuilder, WeatherTools weatherTools) {
        log.info("Building weatherChatClient with no tools and no memory");
        return chatClientBuilder
                .defaultSystem("""
                            You are a concise and accurate assistant. Answer directly without unnecessary elaboration.
                            When asked about weather, always confirm the city name and user metric units unless the user specifies otherwise.
                        """)
                .defaultAdvisors(new TokenCountAdvisor(), new SimpleLoggerAdvisor())
                .defaultTools(weatherTools)
                .build();
    }


    @Bean
    public ChatClient ragChatClient(ChatClient.Builder chatClientBuilder) {
        log.info("Building RAG ChatClient");
        return chatClientBuilder
                .defaultSystem("""
                        You are a helpful assistant. Answer questions using only the context provided below.
                        If the context does not contain enough information to answer the question, say so clearly.
                        Do not make up facts.
                        """)
                .defaultAdvisors(new TokenCountAdvisor(), new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    public ChatClient agentChatClient(ChatClient.Builder chatClientBuilder,
                                      SessionMemoryProperties sessionMemoryProperties,
                                      SessionService sessionService) {
        log.info("Building Agent ChatClient");
        List<Advisor> advisors = new ArrayList<>(SessionAdvisors.builder(sessionService)
                .compaction(new TurnCountTrigger(
                                sessionMemoryProperties.compactAfterTurns()),
                        WindowCompactionStrategy.builder().lastTurns(sessionMemoryProperties.keepTurns())
                                .build())
                .build());

        advisors.add(new SimpleLoggerAdvisor());
        advisors.add(new TokenCountAdvisor());
        return chatClientBuilder.defaultSystem("You are a concise and accurate assistant. Answer directly without unnecessary elaboration.")
                .defaultAdvisors(advisors)
                .build();
    }

}
