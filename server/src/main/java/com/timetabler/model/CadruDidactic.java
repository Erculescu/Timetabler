package com.timetabler.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class CadruDidactic {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nume;
    private String email;
    private Long grad;

    @OneToMany(mappedBy = "cadruDidactic", cascade = CascadeType.ALL)
    private List<Restrictie> restrictii;

    @OneToOne(mappedBy = "cadruDidactic", cascade = CascadeType.ALL)
    private ProfessorConstraint professorConstraint;

    @OneToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;
}
