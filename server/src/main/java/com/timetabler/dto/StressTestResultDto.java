package com.timetabler.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StressTestResultDto {
    private long dataGenerationTimeMs;
    private long algorithmExecutionTimeMs;
    private int totalProfessorsGenerated;
    private int totalRequestsGenerated;
    private int totalRoomsGenerated;
    private int maxPossibleTimeslots;
    private int requestsSuccessfullyAssigned;
    private int requestsUnassigned;
    private double peakRamUsageMb;
    private double constraintFulfillmentPercentage;
}
