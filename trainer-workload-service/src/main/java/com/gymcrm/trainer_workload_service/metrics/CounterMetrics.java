package com.gymcrm.trainer_workload_service.metrics;

import com.gymcrm.trainer_workload_service.service.HealthService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev","stg","prod"})
@RequiredArgsConstructor
public class CounterMetrics {

    private final HealthService healthService;
    private final MeterRegistry meterRegistry;

    private Counter trainerCheckFailCounter;
    private Counter healthCheckSuccessCounter;
    private Counter healthCheckFailureCounter;

    @PostConstruct
    public void registerCounters() {
        trainerCheckFailCounter = Counter.builder("gym_trainer_check_fail_total")
                .description("Total number of trainer activity check failures")
                .register(meterRegistry);

        healthCheckSuccessCounter = Counter.builder("gym_health_check_success_total")
                .description("Total number of successful gym health checks")
                .register(meterRegistry);

        healthCheckFailureCounter = Counter.builder("gym_health_check_failure_total")
                .description("Total number of failed gym health checks")
                .register(meterRegistry);
    }

    @Scheduled(fixedDelay = 600000)
    public void countHealthChecks() {
        boolean trainerActive = healthService.isTrainerActive();
        boolean gymHealthy = healthService.isWorkloadHealthy();

        if (!trainerActive) {
            trainerCheckFailCounter.increment();
        }
        if (trainerActive && gymHealthy) {
            healthCheckSuccessCounter.increment();
        }
        else {
            healthCheckFailureCounter.increment();
        }
    }
}
