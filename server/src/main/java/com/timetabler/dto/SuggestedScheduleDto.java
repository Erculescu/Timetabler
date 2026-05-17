package com.timetabler.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SuggestedScheduleDto {
    private Long idCerere;
    private Long idDisciplina;
    private String tip;
    private Long idSerieGrupa;
    private Long idSala;
    private Long idCadruDidactic;
    private String timeslot;
}
