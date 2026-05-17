package com.timetabler.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Sala {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nume;
    private int scaune;
    private int pcs;

    @Column(name = "are_proiector")
    private Boolean areProiector;

    @Enumerated(EnumType.STRING)
    private Echipare echipare;

    @Column(name = "curs_seminar")
    private Boolean cursSeminar; // true for course, false for seminar? or indicates it can hold both?

    @ManyToOne
    @JoinColumn(name = "cladire_id")
    @JsonIgnore
    private Cladire cladire;
}
