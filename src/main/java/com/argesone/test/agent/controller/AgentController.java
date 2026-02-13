package com.argesone.test.agent.controller;

import com.argesone.test.agent.dto.CodeGenerationRequest;
import com.argesone.test.agent.dto.ScheduleWorkflowRequest;
import com.argesone.test.agent.model.AgentWorkflow;
import com.argesone.test.agent.model.CodeGenerationResult;
import com.argesone.test.agent.model.WorkflowExecutionResult;
import com.argesone.test.agent.service.AgentOrchestrationService;
import com.argesone.test.agent.service.AgentSchedulerService;
import com.argesone.test.agent.service.CodeGenerationAgentService;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private final CodeGenerationAgentService codeGenerationAgentService;
    private final AgentOrchestrationService agentOrchestrationService;
    private final AgentSchedulerService agentSchedulerService;

    public AgentController(
        CodeGenerationAgentService codeGenerationAgentService,
        AgentOrchestrationService agentOrchestrationService,
        AgentSchedulerService agentSchedulerService
    ) {
        this.codeGenerationAgentService = codeGenerationAgentService;
        this.agentOrchestrationService = agentOrchestrationService;
        this.agentSchedulerService = agentSchedulerService;
    }

    @PostMapping("/code/generate")
    public CodeGenerationResult generateCode(@RequestBody CodeGenerationRequest request) {
        return codeGenerationAgentService.generate(request);
    }

    @PostMapping("/workflows/run")
    public WorkflowExecutionResult runWorkflow(@RequestBody AgentWorkflow workflow) {
        return agentOrchestrationService.run(workflow);
    }

    @PostMapping("/schedules/fixed-rate")
    public Map<String, Object> scheduleWorkflow(@RequestBody ScheduleWorkflowRequest request) {
        return agentSchedulerService.scheduleAtFixedRate(
            request.jobName(),
            request.intervalSeconds(),
            request.workflow()
        );
    }

    @DeleteMapping("/schedules/{jobId}")
    public Map<String, Object> cancelJob(@PathVariable String jobId) {
        return Map.of(
            "jobId", jobId,
            "cancelled", agentSchedulerService.cancel(jobId)
        );
    }

    @GetMapping("/schedules")
    public Map<String, Object> listSchedules() {
        return agentSchedulerService.listJobs();
    }
}
