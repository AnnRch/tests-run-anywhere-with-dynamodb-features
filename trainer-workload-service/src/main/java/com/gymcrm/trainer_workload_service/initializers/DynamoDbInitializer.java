package com.gymcrm.trainer_workload_service.initializers;

import com.gymcrm.trainer_workload_service.entity.dynamodb.DynamoDbWorkloadEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.ResourceNotFoundException;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DynamoDbInitializer implements CommandLineRunner {

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;

    @Override
    public void run(String... args) throws Exception {
        log.info("Checking if DynamoDB table exists...");

        DynamoDbTable<DynamoDbWorkloadEntity> table = dynamoDbEnhancedClient.table(
                "trainer_workload",
                TableSchema.fromBean(DynamoDbWorkloadEntity.class)
        );

        try {
            table.describeTable();
            log.info("Table 'trainer_workload' already exists.");
        } catch (ResourceNotFoundException e) {
            log.info("Table 'trainer_workload' not found. Creating table...");
            createTable(table);
        }
    }

    private void createTable(DynamoDbTable<DynamoDbWorkloadEntity> table) {
        table.createTable(builder -> builder
                .provisionedThroughput(b -> b.readCapacityUnits(5L).writeCapacityUnits(5L))
                .globalSecondaryIndices(gsi -> gsi
                        .indexName("idx_trainer_name")
                        .provisionedThroughput(b -> b.readCapacityUnits(5L).writeCapacityUnits(5L))
                        .projection(p -> p.projectionType(ProjectionType.ALL))
                )
        );
        log.info("Table creation initiated. Note: It may take a few seconds to become ACTIVE.");
    }
}

