package com.gymcrm.trainer_workload_service.repository.dynamodb;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;
import com.gymcrm.trainer_workload_service.entity.dynamodb.DynamoDbWorkloadEntity;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;

import java.util.List;

public interface DynamoDBQueryRepository {

    DynamoDbTable<DynamoDbWorkloadEntity> getTable();
    Integer getSumDurationByTrainerUserNameAndYearAndMonth(String userName, int year, int month);
    TrainerWorkloadResponse findByTrainerUserNameAndYear(String userName, int year);
    public TrainerWorkloadResponse findByTrainerUserNameAndYearAndMonth(String userName, int year, int month);
    List<TrainerWorkloadResponse> findByTrainerName(String firstName, String lastName);
    TrainerWorkloadResponse findByTrainerUserName(String userName);
}
