package com.timetabler.service;

import com.timetabler.dto.StressTestResultDto;
import com.timetabler.dto.SuggestionResponseDto;
import com.timetabler.model.*;
import com.timetabler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StressTestService {

    private final UserRepository userRepository;
    private final CadruDidacticRepository professorRepository;
    private final ProfessorConstraintRepository constraintRepository;
    private final SalaRepository salaRepository;
    private final CerereRepository cerereRepository;
    private final SuggestionService suggestionService;
    private final PasswordEncoder passwordEncoder;
    private final RestrictieRepository restrictieRepository;

    public StressTestResultDto runStressTest(int numProfessors, int requestsPerProfessor, int numRooms) {
        String testId = UUID.randomUUID().toString().substring(0, 8);

        long startGenTime = System.currentTimeMillis();

        // 1. Generate Rooms
        for (int i = 0; i < numRooms; i++) {
            Sala room = Sala.builder()
                    .nume("StressRoom_" + testId + "_" + i)
                    .scaune(50)
                    .pcs(0)
                    .areProiector(true)
                    // Half are courses, half are seminars
                    .cursSeminar(i % 2 == 0)
                    .echipare(i % 2 == 0 ? Echipare.STANDARD : Echipare.LABORATOR)
                    .build();
            salaRepository.save(room);
        }

        // 2. Generate Professors, Constraints, and Requests
        for (int i = 0; i < numProfessors; i++) {
            String username = "stress_prof_" + testId + "_" + i;

            User user = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode("password"))
                    .role(Role.PROFESSOR)
                    .build();
            user = userRepository.save(user);

            CadruDidactic prof = CadruDidactic.builder()
                    .nume("Stress Professor " + testId + " " + i)
                    .email(username + "@test.com")
                    .user(user)
                    .build();
            prof = professorRepository.save(prof);

            boolean onlyMorning = (i % 5 == 0);
            boolean consecutiveCourses = (i % 3 == 0);
            int maxDays = (i % 4 == 0) ? 3 : ((i % 2 == 0) ? 4 : 5);
            String blockedDay = (i % 7 == 0) ? "Monday" : ((i % 7 == 1) ? "Friday" : "");

            ProfessorConstraint constraint = ProfessorConstraint.builder()
                    .cadruDidactic(prof)
                    .onlyMorning(onlyMorning)
                    .consecutiveCourses(consecutiveCourses)
                    .maxDays(maxDays)
                    .blockedDay(blockedDay)
                    .build();
            constraintRepository.save(constraint);

            // Hard constraints (Exclude specific slots)
            if (i % 6 == 0) {
                // Block Monday slot 3 and 5
                restrictieRepository.save(Restrictie.builder().cadruDidactic(prof).codTimeslot(13L).build());
                restrictieRepository.save(Restrictie.builder().cadruDidactic(prof).codTimeslot(15L).build());
            } else if (i % 8 == 0) {
                // Block Friday completely
                for (long slot = 1; slot <= 7; slot++) {
                    restrictieRepository.save(Restrictie.builder().cadruDidactic(prof).codTimeslot(50L + slot).build());
                }
            }

            for (int j = 0; j < requestsPerProfessor; j++) {
                Cerere req = Cerere.builder()
                        .idCadruDidactic(prof.getId())
                        .status(StatusCerere.APPROVED)
                        .tip(j % 2 == 0 ? "SERIES" : "GROUP")
                        .build();
                cerereRepository.save(req);
            }
        }

        long endGenTime = System.currentTimeMillis();
        long generationTimeMs = endGenTime - startGenTime;

        // 3. Run Algorithm
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Request GC to get a stable baseline
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();

        long startAlgoTime = System.currentTimeMillis();
        try {
            suggestionService.generateGlobalSuggestions();
        } catch (Exception e) {
            System.err.println("Algorithm failed during stress test: " + e.getMessage());
            e.printStackTrace();
        }
        long endAlgoTime = System.currentTimeMillis();

        long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
        double usedRamMb = (memoryAfter - memoryBefore) / (1024.0 * 1024.0);
        // Fallback to 0 if GC cleared more than was allocated
        double peakRamMb = Math.max(0, usedRamMb);

        long algoTimeMs = endAlgoTime - startAlgoTime;

        // 4. Calculate Stats
        int assigned = 0;
        int unassigned = 0;
        int totalConstraints = 0;
        int fulfilledConstraints = 0;

        for (int i = 0; i < numProfessors; i++) {
            String username = "stress_prof_" + testId + "_" + i;
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                CadruDidactic prof = professorRepository.findByUser_Username(username).orElse(null);
                if (prof != null) {
                    for (Cerere req : cerereRepository.findByIdCadruDidactic(prof.getId())) {
                        if (req.getTimeslot() != null && !req.getTimeslot().isEmpty()) {
                            assigned++;
                        } else {
                            unassigned++;
                        }
                    }

                    SuggestionResponseDto dto = suggestionService.suggestTimetable(username);
                    totalConstraints += dto.getTotalConstraints();
                    fulfilledConstraints += dto.getFulfilledConstraints();
                }
            }
        }

        double fulfillmentPercentage = totalConstraints > 0 ? (fulfilledConstraints * 100.0) / totalConstraints : 100.0;

        return StressTestResultDto.builder()
                .dataGenerationTimeMs(generationTimeMs)
                .algorithmExecutionTimeMs(algoTimeMs)
                .totalProfessorsGenerated(numProfessors)
                .totalRequestsGenerated(numProfessors * requestsPerProfessor)
                .totalRoomsGenerated(numRooms)
                .maxPossibleTimeslots(numRooms * 35) // 5 days * 7 slots
                .requestsSuccessfullyAssigned(assigned)
                .requestsUnassigned(unassigned)
                .peakRamUsageMb(Math.round(peakRamMb * 100.0) / 100.0)
                .constraintFulfillmentPercentage(Math.round(fulfillmentPercentage * 100.0) / 100.0)
                .build();
    }
}
