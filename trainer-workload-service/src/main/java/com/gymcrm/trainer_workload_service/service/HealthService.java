package com.gymcrm.trainer_workload_service.service;

import org.springframework.stereotype.Service;

@Service
public class HealthService {

    public boolean isWorkloadHealthy() {
        return true;
    }

    public boolean isTrainerActive() {
        return true;
    }
}
