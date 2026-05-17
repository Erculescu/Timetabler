package com.timetabler.repository;

import com.timetabler.model.ProfessorConstraint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfessorConstraintRepository extends JpaRepository<ProfessorConstraint, Long> {
    Optional<ProfessorConstraint> findByCadruDidacticId(Long cadruDidacticId);
}
