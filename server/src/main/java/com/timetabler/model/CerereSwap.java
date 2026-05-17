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
public class CerereSwap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private StatusSwap statusSwap;

    @ManyToOne
    @JoinColumn(name = "from_cerere_id")
    private Cerere fromSolicitare;

    @ManyToOne
    @JoinColumn(name = "to_cerere_id")
    private Cerere toSolicitare;
}
