package com.timetabler.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Timeslot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long codTimeslot;

    @OneToMany(mappedBy = "timeslot", cascade = CascadeType.ALL)
    private List<TimeslotGenerat> generatedTimeslots;
}
