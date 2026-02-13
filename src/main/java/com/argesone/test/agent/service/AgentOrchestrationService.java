package com.argesone.test.agent.service;

import com.argesone.test.agent.dto.CodeGenerationRequest;
import com.argesone.test.agent.model.AgentTaskDefinition;
import com.argesone.test.agent.model.AgentTaskType;
import com.argesone.test.agent.model.AgentWorkflow;
import com.argesone.test.agent.model.CodeGenerationResult;
import com.argesone.test.agent.model.WorkflowExecutionResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AgentOrchestrationService {

    private final CodeGenerationAgentService codeGenerationAgentService;

    public AgentOrchestrationService(CodeGenerationAgentService codeGenerationAgentService) {
        this.codeGenerationAgentService = codeGenerationAgentService;
    }

    public WorkflowExecutionResult run(AgentWorkflow workflow) {
        List<Map<String, Object>> taskResults = new ArrayList<>();
        Map<String, Object> context = new LinkedHashMap<>();

        for (AgentTaskDefinition task : workflow.tasks()) {
            Map<String, Object> output = executeTask(task, context);
            context.put(task.id(), output);
            taskResults.add(output);
        }

        return new WorkflowExecutionResult(workflow.id(), workflow.name(), taskResults);
    }

    private Map<String, Object> executeTask(AgentTaskDefinition task, Map<String, Object> context) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("taskId", task.id());
        result.put("taskName", task.name());
        result.put("taskType", task.type());
        result.put("executedAt", Instant.now().toString());

        if (task.type() == AgentTaskType.CODE_GENERATION) {
            result.putAll(handleCodeGeneration(task));
            return result;
        }

        if (task.type() == AgentTaskType.SCHEDULED_JOB) {
            result.put("message", "Scheduled job metadata evaluated in orchestration flow.");
            result.put("config", task.config());
            return result;
        }

        result.put("message", "Custom action executed.");
        result.put("config", task.config());
        result.put("contextKeys", context.keySet());
        return result;
    }

    private Map<String, Object> handleCodeGeneration(AgentTaskDefinition task) {
        Map<String, Object> config = task.config() == null ? Map.of() : task.config();
        CodeGenerationRequest request = new CodeGenerationRequest(
            (String) config.getOrDefault("prompt", "generate runnable task"),
            (String) config.getOrDefault("className", "GeneratedTask"),
            (String) config.getOrDefault("packageName", "com.example.generated"),
            "java"
        );
        CodeGenerationResult result = codeGenerationAgentService.generate(request);
        return Map.of(
            "summary", result.summary(),
            "code", result.code()
        );
    }
}
