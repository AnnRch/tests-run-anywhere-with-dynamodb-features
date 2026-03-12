package com.gymcrm.trainer_workload_service.repository.dynamodb.impl;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadRequestDTO;
import com.gymcrm.trainer_workload_service.entity.dynamodb.DynamoDbWorkloadEntity;
import com.gymcrm.trainer_workload_service.entity.dynamodb.MonthSummary;
import com.gymcrm.trainer_workload_service.repository.dynamodb.DynamoDBCommandRepository;
import com.gymcrm.trainer_workload_service.repository.dynamodb.DynamoDBQueryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@Slf4j
@Profile("dynamodb")
public class DynamoDBCommandRepositoryImpl implements DynamoDBCommandRepository {

    private final DynamoDBQueryRepository queryRepository;
    private final DynamoDbEnhancedClient enhancedClient;

    @Override
    public void createTrainerIfNotExists(TrainerWorkloadRequestDTO trainerWorkload) {
        String yearKey = "YEAR#" + trainerWorkload.getDate().getYear();

        DynamoDbWorkloadEntity entity = queryRepository.getTable().getItem(Key.builder()
                .partitionValue(trainerWorkload.getUserName())
                .sortValue(yearKey)
                .build());

        if (entity == null) {
            entity = new DynamoDbWorkloadEntity();
            entity.setUserName(trainerWorkload.getUserName());
            entity.setYearKey(yearKey);
            entity.setFirstName(trainerWorkload.getFirstName());
            entity.setLastName(trainerWorkload.getLastName());
            entity.setStatus(trainerWorkload.isActive());
            entity.setMonths(new ArrayList<>());
            entity.setCreatedAt(Instant.now());

            queryRepository.getTable().putItem(entity);
            log.info("Created new trainer workload record for user: {} and year: {}",
                    trainerWorkload.getUserName(), yearKey);
        }
    }

    @Override
    public boolean deleteByUserName(String userName) {
        try {
            var items = queryRepository.getTable().query(QueryConditional.keyEqualTo(k -> k.partitionValue(userName)));
            items.items().forEach(item -> queryRepository.getTable().deleteItem(item));
            return true;
        } catch (Exception e) {
            log.error("Failed to delete records for user: {}", userName, e);
            return false;
        }
    }

    @Override
    public void updateTrainerYearMonthDuration(TrainerWorkloadRequestDTO request) {
        String yearKey = "YEAR#" + request.getDate().getYear();
        int monthValue = request.getDate().getMonthValue();
        int durationChange = calculateDuration(request);

        DynamoDbWorkloadEntity entity = queryRepository.getTable().getItem(Key.builder()
                .partitionValue(request.getUserName())
                .sortValue(yearKey)
                .build());

        if (entity == null) {
            entity = createInitialEntity(request, yearKey);
        }

        if (request.getActionType().equalsIgnoreCase("DELETE")) {
            validateDelete(entity, monthValue, request.getDuration());
        }

        updateMonthsList(entity, monthValue, durationChange);
        entity.setUpdatedAt(Instant.now());

        queryRepository.getTable().putItem(entity);
    }

    private void updateMonthsList(DynamoDbWorkloadEntity entity, int month, int duration) {
        if (entity.getMonths() == null) {
            entity.setMonths(new ArrayList<>());
        }

        Optional<MonthSummary> monthOpt = entity.getMonths().stream()
                .filter(m -> m.getMonth() == month)
                .findFirst();

        if (monthOpt.isPresent()) {
            MonthSummary m = monthOpt.get();
            m.setTotalDuration(m.getTotalDuration() + duration);
        } else {
            entity.getMonths().add(new MonthSummary(month, duration));
        }
    }

    private void validateDelete(DynamoDbWorkloadEntity entity, int month, int requestedSub) {
        MonthSummary monthSummary = entity.getMonths().stream()
                .filter(m -> m.getMonth() == month)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("No record for this month exists to delete from"));

        if (requestedSub > monthSummary.getTotalDuration()) {
            throw new IllegalArgumentException("Requested duration can't be subtracted: current is " + monthSummary.getTotalDuration());
        }
    }

    private DynamoDbWorkloadEntity createInitialEntity(TrainerWorkloadRequestDTO request, String yearKey) {
        DynamoDbWorkloadEntity entity = new DynamoDbWorkloadEntity();
        entity.setUserName(request.getUserName());
        entity.setYearKey(yearKey);
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setStatus(request.isActive());
        entity.setMonths(new ArrayList<>());
        entity.setCreatedAt(Instant.now());
        return entity;
    }

    private int calculateDuration(TrainerWorkloadRequestDTO dto){
        if (dto.getActionType() == null) {
            return 0;
        }
        return switch (dto.getActionType()) {
            case "ADD" -> dto.getDuration();
            case "DELETE" -> -dto.getDuration();
            default -> 0;
        };
    }
}
