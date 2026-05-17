package com.timetabler.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Cerere {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cerere")
    private Long id;

    @Column(name = "id_serie_grupa")
    private Long idSerieGrupa; // Could map to Serie or Grupa entity

    @Column(name = "id_disciplina")
    private Long idDisciplina; // Could map to Disciplina entity

    @Column(name = "id_cadru_didactic")
    private Long idCadruDidactic;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusCerere status;

    @Column(name = "tip")
    private String tip; // "SERIES" or "GROUP"

    @Column(name = "id_sala")
    private Long idSala;

    @Column(name = "timeslot")
    private String timeslot; // Format: "DayIndexSlotIndex" e.g., "11" for Monday 1st slot

    @Column(name = "suggested_id_sala")
    private Long suggestedIdSala;

    @Column(name = "suggested_timeslot")
    private String suggestedTimeslot;
}
