package com.timetabler.repository;

import com.timetabler.model.Cerere;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CerereRepository extends JpaRepository<Cerere, Long> {

    List<Cerere> findByIdCadruDidactic(Long idCadruDidactic);

    List<Cerere> findByStatus(com.timetabler.model.StatusCerere status);
}
