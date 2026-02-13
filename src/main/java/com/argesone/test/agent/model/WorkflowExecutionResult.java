package com.argesone.test.agent.model;

import java.util.List;
import java.util.Map;

public record WorkflowExecutionResult(
    String workflowId,
    String workflowName,
    List<Map<String, Object>> taskResults
) {
}
