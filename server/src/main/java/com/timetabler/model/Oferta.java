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
public class Oferta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_oferta")
    private Long id;

    @Column(name = "id_cadru_didactic")
    private Long idCadruDidactic;

    @Column(name = "id_disciplina")
    private Long idDisciplina;

    @Column(name = "tip_activitate")
    private Boolean tipActivitate;
}
