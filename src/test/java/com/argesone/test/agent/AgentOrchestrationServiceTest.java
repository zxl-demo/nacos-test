package com.argesone.test.agent;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.argesone.test.agent.model.AgentTaskDefinition;
import com.argesone.test.agent.model.AgentTaskType;
import com.argesone.test.agent.model.AgentWorkflow;
import com.argesone.test.agent.model.WorkflowExecutionResult;
import com.argesone.test.agent.service.AgentOrchestrationService;
import com.argesone.test.agent.service.CodeGenerationAgentService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AgentOrchestrationServiceTest {

    private final AgentOrchestrationService orchestrationService =
        new AgentOrchestrationService(new CodeGenerationAgentService());

    @Test
    void shouldExecuteWorkflowWithCodeAndCustomTasks() {
        AgentWorkflow workflow = new AgentWorkflow(
            "wf-1",
            "demo",
            List.of(
                new AgentTaskDefinition(
                    "task-1",
                    "generate",
                    AgentTaskType.CODE_GENERATION,
                    Map.of("prompt", "create a service", "className", "DemoService")
                ),
                new AgentTaskDefinition(
                    "task-2",
                    "custom",
                    AgentTaskType.CUSTOM_ACTION,
                    Map.of("action", "notify")
                )
            )
        );

        WorkflowExecutionResult result = orchestrationService.run(workflow);

        assertEquals("wf-1", result.workflowId());
        assertEquals(2, result.taskResults().size());
        assertTrue(result.taskResults().get(0).containsKey("code"));
        assertEquals("Custom action executed.", result.taskResults().get(1).get("message"));
    }
}
