package com.timetabler.service;

import com.timetabler.model.*;
import com.timetabler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final CerereRepository cerereRepository;
    private final OfertaRepository ofertaRepository;
    private final TimeslotGeneratRepository timeslotGeneratRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final SerieRepository serieRepository;
    private final GrupaRepository grupaRepository;
    private final SalaRepository salaRepository;

    private final CadruDidacticRepository cadruDidacticRepository;

    public List<Cerere> getAllCereri() {
        return cerereRepository.findAll();
    }

    public List<Cerere> getApprovedRequests() {
        return cerereRepository.findByStatus(StatusCerere.APPROVED);
    }

    public List<Cerere> getRequestsForProfessor(String username) {
        System.out.println("RequestService: Finding professor for username: " + username);
        return cadruDidacticRepository.findByUser_Username(username)
                .map(professor -> {
                    System.out.println("RequestService: Found professor ID: " + professor.getId());
                    List<Cerere> cereri = cerereRepository.findByIdCadruDidactic(professor.getId());
                    System.out.println(
                            "RequestService: Found " + cereri.size() + " cereri for professor ID " + professor.getId());
                    return cereri;
                })
                .orElseGet(() -> {
                    System.out.println("RequestService: Professor not found for username: " + username);
                    return List.of();
                });
    }

    public Cerere createCerere(Cerere cerere, String username) {
        if (cerere.getStatus() == null) {
            cerere.setStatus(StatusCerere.PENDING);
        }

        if (username != null) {
            cadruDidacticRepository.findByUser_Username(username)
                    .ifPresent(prof -> cerere.setIdCadruDidactic(prof.getId()));
        } else if (cerere.getIdCadruDidactic() == null) {
            // If created by Secretary without explicit professor, assign to default
            // professor for MVP
            cadruDidacticRepository.findByUser_Username("professor")
                    .ifPresent(prof -> cerere.setIdCadruDidactic(prof.getId()));
        }
        return cerereRepository.save(cerere);
    }

    public Cerere approveRequest(Long id, Long idSala, String timeslot) {
        return cerereRepository.findById(id).map(c -> {
            c.setStatus(StatusCerere.APPROVED);
            if (idSala != null) {
                c.setIdSala(idSala);
            }
            if (timeslot != null) {
                c.setTimeslot(timeslot);
            }
            return cerereRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("Request not found"));
    }

    public Cerere rejectRequest(Long id) {
        return cerereRepository.findById(id).map(c -> {
            c.setStatus(StatusCerere.REJECTED);
            return cerereRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("Request not found"));
    }

    public String fixData(String username) {
        return cadruDidacticRepository.findByUser_Username(username)
                .map(prof -> {
                    List<Cerere> all = cerereRepository.findAll();
                    int count = 0;
                    for (Cerere c : all) {
                        boolean changed = false;
                        if (c.getIdCadruDidactic() == null) {
                            c.setIdCadruDidactic(prof.getId());
                            changed = true;
                        }
                        // Default existing requests to SERIES if null, assuming series for now
                        if (c.getTip() == null) {
                            c.setTip("SERIES");
                            changed = true;
                        }
                        if (changed) {
                            cerereRepository.save(c);
                            count++;
                        }
                    }
                    return "Fixed " + count + " requests for " + username;
                })
                .orElse("Professor not found");
    }

    public List<Oferta> getAllOferte() {
        return ofertaRepository.findAll();
    }

    public Oferta createOferta(Oferta oferta) {
        return ofertaRepository.save(oferta);
    }

    // Metadata getters
    public List<Sala> getAllRooms() {
        return salaRepository.findAll();
    }

    public List<Disciplina> getAllDisciplines() {
        return disciplinaRepository.findAll();
    }

    public List<Serie> getAllSeries() {
        return serieRepository.findAll();
    }

    public List<Grupa> getAllGroups() {
        return grupaRepository.findAll();
    }

    public List<CadruDidactic> getAllProfessors() {
        return cadruDidacticRepository.findAll();
    }

    // Logic to "match" requests could go here
}
