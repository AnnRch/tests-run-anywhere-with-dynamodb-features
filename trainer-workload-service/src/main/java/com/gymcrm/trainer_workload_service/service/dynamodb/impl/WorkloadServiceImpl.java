package com.gymcrm.trainer_workload_service.service.dynamodb.impl;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequestDTO;
import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;
import com.gymcrm.trainer_workload_service.service.dynamodb.WorkloadCommandService;
import com.gymcrm.trainer_workload_service.service.dynamodb.WorkloadQueryService;
import com.gymcrm.trainer_workload_service.service.dynamodb.WorkloadService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Profile("dynamodb")
public class WorkloadServiceImpl implements WorkloadService {

    private final WorkloadQueryService workloadQueryService;
    private final WorkloadCommandService workloadCommandService;

    @Override
    public TrainerWorkloadResponse saveWorkload(TrainerWorkloadRequestDTO request) {
        String userName = request.getUserName();
        int year = request.getDate().getYear();
        int month = request.getDate().getMonthValue();
        Integer summaryDuration = workloadQueryService.getMonthTotalDurationByUserName(
                userName,
                year,
                month
        );

        String actionType = request.getActionType();
        if (actionType != null && actionType.equalsIgnoreCase("DELETE") &&
                request.getDuration() > summaryDuration) {
            throw new IllegalArgumentException("Requested duration is more than available");
        }
        workloadCommandService.saveTrainerData(request);
        return workloadQueryService.findByTrainerUserName(request.getUserName());
    }
}
