package com.gymcrm.trainer_workload_service.entity.dynamodb;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamoDbBean
public class DynamoDbWorkloadEntity {
    private String userName;
    private String yearKey;
    private String firstName;
    private String lastName;
    private Boolean status;
    private List<MonthSummary> months;
    private String trainingName;
    private Instant createdAt;
    private Instant updatedAt;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("userName")
    public String getUserName() { return userName; }

    @DynamoDbSortKey
    @DynamoDbAttribute("Year")
    public String getYearKey() { return yearKey; }

    @DynamoDbSecondaryPartitionKey(indexNames = "idx_trainer_name")
    public String getFirstName() { return firstName; }

    @DynamoDbSecondarySortKey(indexNames = "idx_trainer_name")
    public String getLastName() { return lastName; }

    @DynamoDbAttribute("months")
    public List<MonthSummary> getMonths() {
        return months;
    }
}
