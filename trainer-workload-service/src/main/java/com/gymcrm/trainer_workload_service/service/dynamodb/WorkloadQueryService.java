package com.gymcrm.trainer_workload_service.service.dynamodb;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;

import java.util.List;

public interface WorkloadQueryService {
    TrainerWorkloadResponse findByTrainerUserName(String userName);
    TrainerWorkloadResponse findByTrainerUserNameAndYear(String userName, int year);
    TrainerWorkloadResponse findByTrainerUserNameAndYearAndMonth(String userName, int year, int month);
    Integer getMonthTotalDurationByUserName(String userName, int year, int month);
    List<TrainerWorkloadResponse> findByTrainerName(String firstName, String lastName);
}
