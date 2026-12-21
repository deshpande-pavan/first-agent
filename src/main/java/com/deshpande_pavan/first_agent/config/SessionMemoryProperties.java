package com.deshpande_pavan.first_agent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.util.Assert;

@ConfigurationProperties(prefix = "agent.memory")
public record SessionMemoryProperties(
        @DefaultValue("20") int compactAfterTurns,
        @DefaultValue("10") int keepTurns
) {
    public SessionMemoryProperties {
        Assert.isTrue(keepTurns >= 1, "compactAfterTurns must be at least 1");
        Assert.isTrue(keepTurns < compactAfterTurns, "agent.memory.keepTurns must be less than agent.memory.compact-after-turns");
    }

}

