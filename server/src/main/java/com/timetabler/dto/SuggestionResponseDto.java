package com.timetabler.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class SuggestionResponseDto {
    private List<SuggestedScheduleDto> suggestedTimetable;
    private int fulfillmentPercentage;
    private int totalConstraints;
    private int fulfilledConstraints;
}
