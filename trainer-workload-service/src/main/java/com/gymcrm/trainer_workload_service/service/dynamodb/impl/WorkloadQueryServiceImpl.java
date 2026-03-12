package com.gymcrm.trainer_workload_service.service.dynamodb.impl;

import com.gymcrm.trainer_workload_service.dto.TrainerWorkloadResponse;
import com.gymcrm.trainer_workload_service.repository.dynamodb.DynamoDBQueryRepository;
import com.gymcrm.trainer_workload_service.service.dynamodb.WorkloadQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Profile("dynamodb")
public class WorkloadQueryServiceImpl implements WorkloadQueryService {

    private final DynamoDBQueryRepository dynamoDBQueryRepository;

    @Override
    public TrainerWorkloadResponse findByTrainerUserName(String userName) {
        return dynamoDBQueryRepository.findByTrainerUserName(userName);
    }

    @Override
    public TrainerWorkloadResponse findByTrainerUserNameAndYear(String userName, int year) {
        return dynamoDBQueryRepository.findByTrainerUserNameAndYear(userName, year);
    }

    @Override
    public TrainerWorkloadResponse findByTrainerUserNameAndYearAndMonth(String userName, int year, int month) {
        return dynamoDBQueryRepository.findByTrainerUserNameAndYearAndMonth(userName, year, month);
    }

    @Override
    public Integer getMonthTotalDurationByUserName(String userName, int year, int month) {
        return dynamoDBQueryRepository.getSumDurationByTrainerUserNameAndYearAndMonth(userName, year, month);
    }

    @Override
    public List<TrainerWorkloadResponse> findByTrainerName(String firstName, String lastName) {
        return dynamoDBQueryRepository.findByTrainerName(firstName, lastName);
    }
}
