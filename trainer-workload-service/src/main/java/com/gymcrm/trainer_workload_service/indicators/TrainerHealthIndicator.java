package com.gymcrm.trainer_workload_service.indicators;

import com.gymcrm.trainer_workload_service.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrainerHealthIndicator implements HealthIndicator {

    private final HealthService healthService;

    @Override
    public Health health() {
        return healthService.isTrainerActive()
                ? Health.up().withDetail("At least one trainer is active", true).build()
                : Health.down().withDetail("At least one trainer is active",false).build();
    }
}
