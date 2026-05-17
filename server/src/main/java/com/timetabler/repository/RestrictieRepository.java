package com.timetabler.repository;

import com.timetabler.model.Restrictie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RestrictieRepository extends JpaRepository<Restrictie, Long> {
    List<Restrictie> findByCadruDidacticId(Long cadruDidacticId);

    @Transactional
    void deleteByCadruDidacticId(Long cadruDidacticId);
}
