package com.gymcrm.trainer_workload_service.service.dynamodb.impl;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequestDTO;
import com.gymcrm.trainer_workload_service.repository.dynamodb.DynamoDBCommandRepository;
import com.gymcrm.trainer_workload_service.service.dynamodb.WorkloadCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Profile("dynamodb")
public class WorkloadCommandServiceImpl implements WorkloadCommandService {

    private final DynamoDBCommandRepository dynamoDBCommandRepository;

    @Override
    public void createTrainerProfile(TrainerWorkloadRequestDTO request) {
        dynamoDBCommandRepository.createTrainerIfNotExists(request);
    }

    @Override
    public void saveTrainerData(TrainerWorkloadRequestDTO request) {
        dynamoDBCommandRepository.updateTrainerYearMonthDuration(request);
    }

    @Override
    public boolean deleteByTrainerUserName(String userName) {
        return dynamoDBCommandRepository.deleteByUserName(userName);
    }
}
