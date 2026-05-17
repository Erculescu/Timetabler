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
public class Disciplina {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String denumire;

    @Enumerated(EnumType.STRING)
    private RestrictiiTehnologice restrictiiTehnologice;

    private Boolean cursSem; // True for Course, False for Seminar?
    private Boolean saptamanal;

    @Enumerated(EnumType.STRING)
    private RestrictiiCurs restrictiiCurs;

    @Enumerated(EnumType.STRING)
    private RestrictiiSeminar restrictiiSeminar;
}
