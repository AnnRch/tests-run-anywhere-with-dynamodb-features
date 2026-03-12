package com.gymcrm.trainer_workload_service.service.dynamodb;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequestDTO;

public interface WorkloadCommandService {
    void createTrainerProfile(TrainerWorkloadRequestDTO request);
    void saveTrainerData(TrainerWorkloadRequestDTO request);
    boolean deleteByTrainerUserName(String userName);
}
