package com.gymcrm.trainer_workload_service.entity.dynamodb;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamoDbBean
public class MonthSummary {

    private Integer month;
    private Integer totalDuration;

    @DynamoDbAttribute("month")
    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    @DynamoDbAttribute("duration")
    public Integer getTotalDuration() { return totalDuration; }
    public void setTotalDuration(Integer duration) { this.totalDuration = duration; }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MonthSummary that = (MonthSummary) o;
        return Objects.equals(month, that.month) && Objects.equals(totalDuration, that.totalDuration);
    }

    @Override
    public int hashCode() {
        return Objects.hash(month, totalDuration);
    }

    @Override
    public String toString() {
        return "MonthSummary{" +
                "month=" + month +
                ", totalDuration=" + totalDuration +
                '}';
    }
}
