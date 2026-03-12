package com.gymcrm.trainer_workload_service.repository.dynamodb;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequest;
import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequestDTO;

public interface DynamoDBCommandRepository {
    void createTrainerIfNotExists(TrainerWorkloadRequestDTO trainerWorkload);
    boolean deleteByUserName(String userName);
    void updateTrainerYearMonthDuration(TrainerWorkloadRequestDTO request);
}
