package com.gymcrm.trainer_workload_service.mappers;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;
import com.gymcrm.trainer_workload_service.dto.enums.TrainerStatus;
import com.gymcrm.trainer_workload_service.entity.dynamodb.DynamoDbWorkloadEntity;
import com.gymcrm.trainer_workload_service.entity.dynamodb.MonthSummary;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class DynamoWorkloadEntityMapper {
   public TrainerWorkloadResponse toTrainerWorkloadResponse(DynamoDbWorkloadEntity entity) {

       if (entity == null) {
           return null;
       }

       TrainerWorkloadResponse response = new TrainerWorkloadResponse();

       response.setUserName(entity.getUserName());
       response.setFirstName(entity.getFirstName());
       response.setLastName(entity.getLastName());

       if (entity.getStatus() != null) {
           response.setStatus(entity.getStatus() ? TrainerStatus.ACTIVE : TrainerStatus.NOT_ACTIVE);
       }

       if (entity.getYearKey() != null && entity.getMonths() != null) {
           try {
               Integer year = Integer.parseInt(entity.getYearKey().replace("YEAR#", ""));

               Map<Integer, Integer> monthMap = new HashMap<>();
               for (MonthSummary month : entity.getMonths()) {
                   monthMap.put(month.getMonth(), month.getTotalDuration());
               }

               Map<Integer, Map<Integer, Integer>> workloadSummary = new HashMap<>();
               workloadSummary.put(year, monthMap);

               response.setTrainingDurationSummary(workloadSummary);
           } catch (NumberFormatException e) {
               response.setTrainingDurationSummary(Collections.emptyMap());
           }
       }
       return response;
    }
}
