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
public class Serie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nume;
    private Long dimensiune;

    @ManyToOne
    @JoinColumn(name = "facultate_id")
    @JsonIgnore
    private Facultate facultate;

    @OneToMany(mappedBy = "serie", cascade = CascadeType.ALL)
    private List<Grupa> grupe;
}
