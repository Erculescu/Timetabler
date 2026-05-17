package com.timetabler.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "professor_constraints")
public class ProfessorConstraint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "cadru_didactic_id", unique = true)
    @JsonIgnore
    private CadruDidactic cadruDidactic;

    private Boolean onlyMorning; // true if they prefer morning slots (e.g. 1, 2, 3)
    private Boolean consecutiveCourses; // true if no gaps
    private Integer maxDays; // e.g. 1 or 2
    private String blockedDay; // e.g. "Monday", "Friday", or empty
}
