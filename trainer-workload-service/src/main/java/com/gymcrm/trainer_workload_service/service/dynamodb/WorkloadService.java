package com.gymcrm.trainer_workload_service.service.dynamodb;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequestDTO;
import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;

public interface WorkloadService {
    TrainerWorkloadResponse saveWorkload(TrainerWorkloadRequestDTO request);
}
