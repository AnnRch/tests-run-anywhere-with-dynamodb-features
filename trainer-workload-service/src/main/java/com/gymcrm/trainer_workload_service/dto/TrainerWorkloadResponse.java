package com.gymcrm.trainer_workload_service.dto;

import com.gymcrm.trainer_workload_service.dto.enums.TrainerStatus;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerWorkloadResponse {
    private String userName;
    private String firstName;
    private String lastName;
    private TrainerStatus status;
    private Map<Integer, Map<Integer, Integer>> trainingDurationSummary;
}