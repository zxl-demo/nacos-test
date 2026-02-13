package com.argesone.test.agent.model;

import java.util.List;

public record AgentWorkflow(
    String id,
    String name,
    List<AgentTaskDefinition> tasks
) {
}
