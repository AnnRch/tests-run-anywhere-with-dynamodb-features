package com.gymcrm.trainer_workload_service.indicators;

import com.gymcrm.trainer_workload_service.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WorkloadHealthIndicator implements HealthIndicator {
    private final HealthService healthService;

    @Override
    public Health health() {
        return healthService.isWorkloadHealthy()
                ? Health.up()
                .withDetail("At least 3 trainings per week with at least 3 trainees enrolled",true)
                .build()
                : Health.down()
                .withDetail("At least 3 trainings per week with at least 3 trainees enrolled",false)
                .build();
    }
}
