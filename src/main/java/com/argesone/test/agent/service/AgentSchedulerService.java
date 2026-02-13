package com.argesone.test.agent.service;

import com.argesone.test.agent.model.AgentWorkflow;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

@Service
public class AgentSchedulerService {

    private final TaskScheduler taskScheduler;
    private final AgentOrchestrationService agentOrchestrationService;
    private final Map<String, ScheduledJobMeta> jobs = new ConcurrentHashMap<>();

    public AgentSchedulerService(TaskScheduler taskScheduler, AgentOrchestrationService agentOrchestrationService) {
        this.taskScheduler = taskScheduler;
        this.agentOrchestrationService = agentOrchestrationService;
    }

    public Map<String, Object> scheduleAtFixedRate(String name, long intervalSeconds, AgentWorkflow workflow) {
        String jobId = UUID.randomUUID().toString();
        Runnable runnable = () -> agentOrchestrationService.run(workflow);
        ScheduledFuture<?> future = taskScheduler.scheduleAtFixedRate(runnable, Duration.ofSeconds(intervalSeconds));
        jobs.put(jobId, new ScheduledJobMeta(jobId, name, intervalSeconds, Instant.now(), future));

        return Map.of(
            "jobId", jobId,
            "jobName", name,
            "intervalSeconds", intervalSeconds,
            "status", "SCHEDULED"
        );
    }

    public boolean cancel(String jobId) {
        ScheduledJobMeta meta = jobs.remove(jobId);
        return meta != null && meta.future().cancel(true);
    }

    public Map<String, Object> listJobs() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("total", jobs.size());
        response.put("jobs", jobs.values().stream().map(j -> Map.of(
            "jobId", j.jobId(),
            "jobName", j.jobName(),
            "intervalSeconds", j.intervalSeconds(),
            "createdAt", j.createdAt().toString(),
            "cancelled", j.future().isCancelled()
        )).toList());
        return response;
    }

    private record ScheduledJobMeta(
        String jobId,
        String jobName,
        long intervalSeconds,
        Instant createdAt,
        ScheduledFuture<?> future
    ) {
    }
}
