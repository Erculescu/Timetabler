package com.timetabler.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UnfulfilledRequestDto {
    private String professorName;
    private String disciplineName;
    private String targetName; // Serie or Group name
    private String timeslot;
    private String roomName;
}
