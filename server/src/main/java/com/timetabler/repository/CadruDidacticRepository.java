package com.timetabler.repository;

import com.timetabler.model.CadruDidactic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CadruDidacticRepository extends JpaRepository<CadruDidactic, Long> {
    Optional<CadruDidactic> findByUser_Username(String username);
}
