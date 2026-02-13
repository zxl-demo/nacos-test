package com.argesone.test.agent.dto;

import com.argesone.test.agent.model.AgentWorkflow;

public record ScheduleWorkflowRequest(
    String jobName,
    long intervalSeconds,
    AgentWorkflow workflow
) {
}
