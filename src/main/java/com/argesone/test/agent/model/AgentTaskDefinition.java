package com.argesone.test.agent.model;

import java.util.Map;

public record AgentTaskDefinition(
    String id,
    String name,
    AgentTaskType type,
    Map<String, Object> config
) {
}
