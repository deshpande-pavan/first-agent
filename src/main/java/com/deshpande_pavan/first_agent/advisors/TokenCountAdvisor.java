package com.deshpande_pavan.first_agent.advisors;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;

@Slf4j
public class TokenCountAdvisor implements CallAdvisor {
    @Override
    public @NonNull ChatClientResponse adviseCall(@NonNull ChatClientRequest chatClientRequest, @NonNull CallAdvisorChain callAdvisorChain) {
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);

        assert chatClientResponse.chatResponse() != null;
        Usage usage = chatClientResponse.chatResponse().getMetadata().getUsage();
        log.info("Token usage - prompt={}, completion={}, total={}", usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens());
        return chatClientResponse;
    }

    @Override
    public @NonNull String getName() {
        return TokenCountAdvisor.class.getSimpleName();
    }

    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }
}
