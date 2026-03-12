package com.gymcrm.trainer_workload_service.metrics;

import com.gymcrm.trainer_workload_service.service.HealthService;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
@RequiredArgsConstructor
public class TimerMetrics {

    private final HealthService healthService;
    private final MeterRegistry meterRegistry;

    private Timer workloadHealthTimer;
    private Timer trainerCheckTimer;

    @PostConstruct
    public void registerTimers() {
        workloadHealthTimer = Timer.builder("gym_health_check_duration_seconds")
                .description("Time taken to compute gym health status")
                .publishPercentiles(0.5, 0.95)
                .register(meterRegistry);

        trainerCheckTimer = Timer.builder("gym_trainer_check_duration_seconds")
                .description("Time taken to verify trainer activity")
                .publishPercentiles(0.5, 0.95)
                .register(meterRegistry);
    }

    @Scheduled(fixedDelay = 60000)
    public void measureTimings() {
        workloadHealthTimer.record(healthService::isWorkloadHealthy);
        trainerCheckTimer.record(healthService::isTrainerActive);
    }
}
