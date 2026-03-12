package com.gymcrm.trainer_workload_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDate;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerWorkloadRequestDTO {
    private String userName;
    private String firstName;
    private String lastName;
    @JsonProperty("isActive")
    private boolean isActive;
    private String trainingName;
    private LocalDate date;
    private Integer duration;
    private String actionType;
    private String transactionId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TrainerWorkloadRequestDTO that = (TrainerWorkloadRequestDTO) o;
        return isActive == that.isActive && Objects.equals(userName, that.userName) && Objects.equals(firstName, that.firstName) && Objects.equals(lastName, that.lastName) && Objects.equals(trainingName, that.trainingName) && Objects.equals(date, that.date) && Objects.equals(duration, that.duration) && Objects.equals(actionType, that.actionType) && Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userName, firstName, lastName, isActive, trainingName, date, duration, actionType, transactionId);
    }

    @Override
    public String toString() {
        return "TrainerWorkloadRequestDTO{" +
                "userName='" + userName + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", isActive=" + isActive +
                ", trainingName='" + trainingName + '\'' +
                ", date=" + date +
                ", duration=" + duration +
                ", actionType='" + actionType + '\'' +
                ", transactionId='" + transactionId + '\'' +
                '}';
    }
}
