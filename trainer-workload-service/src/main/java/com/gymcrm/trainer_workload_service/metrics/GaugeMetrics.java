package com.gymcrm.trainer_workload_service.metrics;

import com.gymcrm.trainer_workload_service.service.HealthService;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Getter
@Component
@Profile({"local","dev","stg","prod"})
@RequiredArgsConstructor
public class GaugeMetrics {
    private final HealthService healthService;
    private final MeterRegistry meterRegistry;

    private volatile double trainerActive;
    private volatile double workloadHealthy;

    @PostConstruct
    public void registerGauges() {
        Gauge.builder("gym_trainer_active", this, trainer -> getTrainerActive())
                .description("1 if there is at least one active trainer, else 0")
                .register(meterRegistry);

        Gauge.builder("workload_health", this, gym -> getWorkloadHealthy())
                .description("1 if at least 3 trainings per week and each training has at least 3 trainees, else 0")
                .register(meterRegistry);
    }

    @Scheduled(fixedDelay = 300000)
    public void updateGaugeValues(){
        trainerActive = healthService.isTrainerActive() ? 1 : 0;
        workloadHealthy = healthService.isWorkloadHealthy() ? 1 : 0;
    }
}
