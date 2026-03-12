package com.gymcrm.trainer_workload_service.repository.dynamodb.impl;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;
import com.gymcrm.trainer_workload_service.dto.enums.TrainerStatus;
import com.gymcrm.trainer_workload_service.entity.dynamodb.DynamoDbWorkloadEntity;
import com.gymcrm.trainer_workload_service.entity.dynamodb.MonthSummary;
import com.gymcrm.trainer_workload_service.mappers.DynamoWorkloadEntityMapper;
import com.gymcrm.trainer_workload_service.repository.dynamodb.DynamoDBQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
@Profile("dynamodb")
public class DynamoDBQueryRepositoryImpl implements DynamoDBQueryRepository {

    private final DynamoDbEnhancedClient enhancedClient;
    private final DynamoWorkloadEntityMapper mapper;

    @Override
    public DynamoDbTable<DynamoDbWorkloadEntity> getTable() {
        return enhancedClient.table("trainer_workload", TableSchema.fromBean(DynamoDbWorkloadEntity.class));
    }

    @Override
    public Integer getSumDurationByTrainerUserNameAndYearAndMonth(String userName, int year, int month) {
        DynamoDbWorkloadEntity entity = getTable().getItem(Key.builder()
                .partitionValue(userName)
                .sortValue("YEAR#" + year)
                .build());

        if (entity == null || entity.getMonths() == null) return 0;

        return entity.getMonths().stream()
                .filter(m -> m.getMonth() == month)
                .mapToInt(MonthSummary::getTotalDuration)
                .sum();
    }

    @Override
    public TrainerWorkloadResponse findByTrainerUserNameAndYear(String userName, int year) {
        DynamoDbWorkloadEntity entity = getTable().getItem(Key.builder()
                .partitionValue(userName)
                .sortValue("YEAR#" + year)
                .build());

        if (entity == null) throw new NoSuchElementException("No workload found");

        return mapper.toTrainerWorkloadResponse(entity);
    }

    @Override
    public TrainerWorkloadResponse findByTrainerUserNameAndYearAndMonth(String userName, int year, int month) {
        Key key = Key.builder()
                .partitionValue(userName)
                .sortValue("YEAR#" + year)
                .build();

        DynamoDbWorkloadEntity entity = getTable().getItem(key);

        if (entity == null) {
            throw new NoSuchElementException("No workload found for user: " + userName + " and year: " + year);
        }

        List<MonthSummary> filteredMonths = entity.getMonths().stream()
                .filter(m -> m.getMonth() != null && m.getMonth() == month)
                .toList();

        if (filteredMonths.isEmpty()) {
            throw new NoSuchElementException("No record found for month: " + month);
        }

        entity.setMonths(filteredMonths);
        return mapper.toTrainerWorkloadResponse(entity);

    }

    @Override
    public List<TrainerWorkloadResponse> findByTrainerName(String firstName, String lastName) {
        DynamoDbIndex<DynamoDbWorkloadEntity> index = getTable().index("idx_trainer_name");

        QueryConditional conditional = QueryConditional
                .keyEqualTo(Key.builder()
                        .partitionValue(firstName)
                        .sortValue(lastName)
                        .build());

        return index.query(conditional).stream()
                .flatMap(page -> page.items().stream())
                .map(mapper::toTrainerWorkloadResponse)
                .collect(Collectors.toList());
    }

    @Override
    public TrainerWorkloadResponse findByTrainerUserName(String userName) {
        List<DynamoDbWorkloadEntity> yearlyEntities = getTable()
                .query(q -> q.queryConditional(QueryConditional.keyEqualTo(k -> k.partitionValue(userName))))
                .items()
                .stream()
                .toList();

        if (yearlyEntities.isEmpty()) {
            throw new NoSuchElementException("Workload for given user name not found");
        }
        return mapToResponse(yearlyEntities);
    }

    private TrainerWorkloadResponse mapToResponse(List<DynamoDbWorkloadEntity> entities) {
        DynamoDbWorkloadEntity first = entities.get(0);

        Map<Integer, Map<Integer, Integer>> summary = new HashMap<>();

        for (DynamoDbWorkloadEntity entity : entities) {
            Integer year = Integer.parseInt(entity.getYearKey().replace("YEAR#", ""));

            Map<Integer, Integer> monthMap = entity.getMonths().stream()
                    .collect(Collectors.toMap(
                            MonthSummary::getMonth,
                            MonthSummary::getTotalDuration,
                            Integer::sum
                    ));

            summary.put(year, monthMap);
        }

        return TrainerWorkloadResponse.builder()
                .userName(first.getUserName())
                .firstName(first.getFirstName())
                .lastName(first.getLastName())
                .status(first.getStatus() ? TrainerStatus.ACTIVE : TrainerStatus.NOT_ACTIVE)
                .trainingDurationSummary(summary)
                .build();
    }
}
