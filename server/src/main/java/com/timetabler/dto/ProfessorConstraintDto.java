package com.timetabler.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfessorConstraintDto {
    private Long id;
    private Boolean onlyMorning;
    private Boolean consecutiveCourses;
    private Integer maxDays;
    private String blockedDay;
    private List<Long> unwantedSlots;
}
