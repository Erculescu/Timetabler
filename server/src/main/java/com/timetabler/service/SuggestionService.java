package com.timetabler.service;

import com.timetabler.dto.SuggestedScheduleDto;
import com.timetabler.dto.SuggestionResponseDto;
import com.timetabler.model.*;
import com.timetabler.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SuggestionService {

    private final CerereRepository cerereRepository;
    private final SalaRepository salaRepository;
    private final ProfessorConstraintRepository constraintRepository;
    private final CadruDidacticRepository profRepository;
    private final RestrictieRepository restrictieRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final SerieRepository serieRepository;
    private final GrupaRepository grupaRepository;

    public SuggestionResponseDto suggestTimetable(String username) {
        CadruDidactic prof = profRepository.findByUser_Username(username)
                .orElseThrow(() -> new RuntimeException("Professor not found"));

        ProfessorConstraint constraints = constraintRepository.findByCadruDidacticId(prof.getId())
                .orElse(new ProfessorConstraint());

        List<Cerere> approvedRequestsWithoutTimeslot = cerereRepository.findByIdCadruDidactic(prof.getId()).stream()
                .filter(c -> c.getStatus() == StatusCerere.APPROVED && c.getTimeslot() != null
                        && !c.getTimeslot().isEmpty())
                .collect(Collectors.toList());

        List<SuggestedScheduleDto> suggested = approvedRequestsWithoutTimeslot.stream()
                .map(req -> SuggestedScheduleDto.builder()
                        .idCerere(req.getId())
                        .idDisciplina(req.getIdDisciplina())
                        .idSerieGrupa(req.getIdSerieGrupa())
                        .tip(req.getTip())
                        .idSala(req.getIdSala())
                        .idCadruDidactic(req.getIdCadruDidactic())
                        .timeslot(req.getTimeslot())
                        .build())
                .collect(Collectors.toList());

        System.out.println("SuggestionService.suggestTimetable for user: " + username);
        System.out.println("Approved requests found with timeslot: " + approvedRequestsWithoutTimeslot.size());
        System.out.println("Total suggested items: " + suggested.size());

        Set<Long> unwantedSlots = restrictieRepository.findByCadruDidacticId(prof.getId()).stream()
                .map(Restrictie::getCodTimeslot)
                .collect(Collectors.toSet());

        int maxConstraints = checkMaxConstraints(constraints, unwantedSlots);
        int fulfilled = evaluateConstraintsFulfillment(constraints, suggested, unwantedSlots);
        int percent = maxConstraints > 0 ? (fulfilled * 100) / maxConstraints : 100;

        return SuggestionResponseDto.builder()
                .suggestedTimetable(suggested)
                .totalConstraints(maxConstraints)
                .fulfilledConstraints(fulfilled)
                .fulfillmentPercentage(percent)
                .build();
    }

    public void generateGlobalSuggestions() {
        System.out.println("SuggestionService.generateGlobalSuggestions STARTED");
        List<CadruDidactic> allProfs = profRepository.findAll();
        System.out.println("Total professors: " + allProfs.size());
        for (CadruDidactic prof : allProfs) {
            if (constraintRepository.findByCadruDidacticId(prof.getId()).isEmpty()) {
                System.out.println("Warning: Professor missing constraints: " + prof.getNume() + ". Assigning default constraints.");
                ProfessorConstraint defaultConstraint = ProfessorConstraint.builder()
                        .cadruDidactic(prof)
                        .onlyMorning(false)
                        .consecutiveCourses(false)
                        .maxDays(5)
                        .blockedDay("")
                        .build();
                constraintRepository.save(defaultConstraint);
            }
        }

        List<Cerere> approvedRequestsWithTimeslot = cerereRepository.findByStatus(StatusCerere.APPROVED).stream()
                .filter(c -> c.getTimeslot() != null && !c.getTimeslot().isEmpty())
                .collect(Collectors.toList());
        List<Cerere> approvedRequestsWithoutTimeslot = cerereRepository.findByStatus(StatusCerere.APPROVED).stream()
                .filter(c -> c.getTimeslot() == null || c.getTimeslot().isEmpty())
                .collect(Collectors.toList());

        List<Sala> rooms = salaRepository.findAll();

        Set<String> occupiedSlots = new HashSet<>();
        for (Cerere req : approvedRequestsWithTimeslot) {
            occupiedSlots.add(req.getIdSala() + "_" + req.getTimeslot());
        }

        List<SuggestedScheduleDto> globalSuggested = new ArrayList<>();

        // Initialize state for round-robin
        Map<Long, ProfessorConstraint> constraintsPerProf = new HashMap<>();
        Map<Long, Set<Long>> unwantedSlotsPerProf = new HashMap<>();
        Map<Long, Set<Integer>> daysUsedPerProf = new HashMap<>();
        Map<Long, Queue<Cerere>> strictRequestsPerProf = new HashMap<>();

        for (CadruDidactic prof : allProfs) {
            constraintsPerProf.put(prof.getId(), constraintRepository.findByCadruDidacticId(prof.getId()).get());
            unwantedSlotsPerProf.put(prof.getId(), restrictieRepository.findByCadruDidacticId(prof.getId()).stream()
                    .map(Restrictie::getCodTimeslot).collect(Collectors.toSet()));
            daysUsedPerProf.put(prof.getId(), new HashSet<>());
            
            List<Cerere> profReqs = approvedRequestsWithoutTimeslot.stream()
                    .filter(c -> c.getIdCadruDidactic() != null && c.getIdCadruDidactic().equals(prof.getId()))
                    .collect(Collectors.toList());
            strictRequestsPerProf.put(prof.getId(), new LinkedList<>(profReqs));
            System.out.println("Init prof: " + prof.getNume() + " with " + profReqs.size() + " requests to schedule.");
        }

        List<Cerere> globalUnmetStrictRequests = new ArrayList<>();
        boolean progress = true;

        // Pass 1: Strict Round-Robin
        System.out.println("--- Starting Pass 1: Strict Round-Robin ---");
        while (progress) {
            progress = false;
            for (CadruDidactic prof : allProfs) {
                Queue<Cerere> reqs = strictRequestsPerProf.get(prof.getId());
                if (reqs != null && !reqs.isEmpty()) {
                    Cerere req = reqs.poll();
                    boolean assigned = assignRequest(req, prof, rooms, occupiedSlots, daysUsedPerProf.get(prof.getId()), globalSuggested,
                            unwantedSlotsPerProf.get(prof.getId()), constraintsPerProf.get(prof.getId()), approvedRequestsWithTimeslot, true);
                    if (!assigned) {
                        globalUnmetStrictRequests.add(req);
                    }
                    progress = true; // We attempted a request this round
                }
            }
        }

        // Pass 2: Relaxed Round-Robin for unmet strict requests
        if (!globalUnmetStrictRequests.isEmpty()) {
            System.out.println("--- Starting Pass 2: Relaxed Round-Robin for " + globalUnmetStrictRequests.size() + " unmet requests ---");
            Map<Long, Queue<Cerere>> relaxedRequestsPerProf = new HashMap<>();
            for (Cerere req : globalUnmetStrictRequests) {
                relaxedRequestsPerProf.computeIfAbsent(req.getIdCadruDidactic(), k -> new LinkedList<>()).add(req);
            }

            progress = true;
            while (progress) {
                progress = false;
                for (CadruDidactic prof : allProfs) {
                    Queue<Cerere> reqs = relaxedRequestsPerProf.get(prof.getId());
                    if (reqs != null && !reqs.isEmpty()) {
                        Cerere req = reqs.poll();
                        boolean assigned = assignRequest(req, prof, rooms, occupiedSlots, daysUsedPerProf.get(prof.getId()), globalSuggested,
                                unwantedSlotsPerProf.get(prof.getId()), constraintsPerProf.get(prof.getId()), approvedRequestsWithTimeslot, false);
                        if (!assigned) {
                            System.out.println("COULD NOT FIND MATCH FOR REQUEST " + req.getId() + " EVEN IN RELAXED MODE FOR PROF " + prof.getNume());
                        }
                        progress = true; // We attempted a request this round
                    }
                }
            }
        }
    }

    private boolean assignRequest(Cerere req, CadruDidactic prof, List<Sala> rooms, Set<String> occupiedSlots,
                                  Set<Integer> daysUsed, List<SuggestedScheduleDto> globalSuggested, Set<Long> unwantedSlots,
                                  ProfessorConstraint constraints, List<Cerere> approvedRequestsWithTimeslot, boolean strictMode) {
        boolean isSeries = "SERIES".equals(req.getTip());
        List<Sala> validRooms = rooms.stream()
                .filter(r -> isSeries ? Boolean.TRUE.equals(r.getCursSeminar())
                        : (r.getEchipare() != null && "LABORATOR".equals(r.getEchipare().name())))
                .collect(Collectors.toList());

        String bestTimeslot = null;
        Long bestRoomId = null;
        int bestScore = -9999;

        for (Sala room : validRooms) {
            for (int day = 1; day <= 5; day++) {
                for (int slot = 1; slot <= 7; slot++) {
                    String timeslot = day + "" + slot;
                    if (occupiedSlots.contains(room.getId() + "_" + timeslot))
                        continue;

                    // Skip if professor explicitly marked this slot as unwanted ONLY in strict mode
                    if (strictMode && unwantedSlots.contains(Long.parseLong(timeslot))) {
                        continue;
                    }

                    // Check if professor is already busy in this timeslot!
                    if (isProfessorBusy(approvedRequestsWithTimeslot, prof.getId(), timeslot) ||
                            isProfessorBusyInSuggested(globalSuggested, prof.getId(), timeslot)) {
                        continue;
                    }

                    // Only base score on own suggested items
                    List<SuggestedScheduleDto> profSuggested = globalSuggested.stream()
                            .filter(s -> s.getIdCadruDidactic() != null && s.getIdCadruDidactic().equals(prof.getId()))
                            .collect(Collectors.toList());

                    int score = evaluateSlot(day, slot, constraints, daysUsed, profSuggested);
                    
                    // In relaxed mode, heavily penalize unwanted slots UNLESS they are adjacent to an existing course
                    if (!strictMode && unwantedSlots.contains(Long.parseLong(timeslot))) {
                        boolean isAdjacent = false;
                        for (SuggestedScheduleDto s : profSuggested) {
                            int existingDay = Integer.parseInt(s.getTimeslot().substring(0, 1));
                            int existingSlot = Integer.parseInt(s.getTimeslot().substring(1));
                            if (existingDay == day && Math.abs(existingSlot - slot) == 1) {
                                isAdjacent = true;
                                break;
                            }
                        }
                        
                        if (isAdjacent) {
                            score += 500; // Strongly prefer this unwanted slot as it's adjacent
                        } else {
                            score -= 2000; // Avoid stray unwanted slots
                        }
                    }

                    if (score > bestScore) {
                        bestScore = score;
                        bestRoomId = room.getId();
                        bestTimeslot = timeslot;
                    }
                }
            }
        }

        if (bestTimeslot != null && bestRoomId != null) {
            System.out.println("Found match for request " + req.getId() + " at room " + bestRoomId + " slot "
                    + bestTimeslot + " (Strict: " + strictMode + ")");
            globalSuggested.add(SuggestedScheduleDto.builder()
                    .idCerere(req.getId())
                    .idDisciplina(req.getIdDisciplina())
                    .idSerieGrupa(req.getIdSerieGrupa())
                    .tip(req.getTip())
                    .idSala(bestRoomId)
                    .idCadruDidactic(req.getIdCadruDidactic())
                    .timeslot(bestTimeslot)
                    .build());
            occupiedSlots.add(bestRoomId + "_" + bestTimeslot);
            daysUsed.add(Integer.parseInt(bestTimeslot.substring(0, 1)));

            // Save directly to the actual timeslot and sala fields
            req.setIdSala(bestRoomId);
            req.setTimeslot(bestTimeslot);
            cerereRepository.save(req);
            return true;
        }
        
        return false;
    }

    private boolean isProfessorBusy(List<Cerere> requests, Long profId, String timeslot) {
        return requests.stream()
                .anyMatch(r -> r.getIdCadruDidactic() != null && r.getIdCadruDidactic().equals(profId) && timeslot.equals(r.getTimeslot()));
    }

    private boolean isProfessorBusyInSuggested(List<SuggestedScheduleDto> suggested, Long profId, String timeslot) {
        return suggested.stream().anyMatch(s -> s.getIdCadruDidactic() != null && s.getIdCadruDidactic().equals(profId) && timeslot.equals(s.getTimeslot()));
    }

    private int checkMaxConstraints(ProfessorConstraint c, Set<Long> unwantedSlots) {
        int count = 0;
        if (Boolean.TRUE.equals(c.getOnlyMorning()))
            count++;
        if (Boolean.TRUE.equals(c.getConsecutiveCourses()))
            count++;
        if (c.getMaxDays() != null && c.getMaxDays() > 0)
            count++;
        if (c.getBlockedDay() != null && !c.getBlockedDay().isEmpty())
            count++;
        if (unwantedSlots != null && !unwantedSlots.isEmpty())
            count++;
        return count;
    }

    private int evaluateConstraintsFulfillment(ProfessorConstraint c, List<SuggestedScheduleDto> suggested, Set<Long> unwantedSlots) {
        if (suggested.isEmpty())
            return 0;
        int fulfilled = 0;

        if (Boolean.TRUE.equals(c.getOnlyMorning())) {
            boolean allMorning = suggested.stream().allMatch(s -> Integer.parseInt(s.getTimeslot().substring(1)) <= 3);
            if (allMorning)
                fulfilled++;
        }

        Set<Integer> days = suggested.stream().map(s -> Integer.parseInt(s.getTimeslot().substring(0, 1)))
                .collect(Collectors.toSet());
        if (c.getMaxDays() != null && c.getMaxDays() > 0) {
            if (days.size() <= c.getMaxDays())
                fulfilled++;
        }

        if (c.getBlockedDay() != null && !c.getBlockedDay().isEmpty()) {
            int blockedDayIdx = getDayIndex(c.getBlockedDay());
            boolean noBlockedDay = suggested.stream()
                    .noneMatch(s -> Integer.parseInt(s.getTimeslot().substring(0, 1)) == blockedDayIdx);
            if (noBlockedDay)
                fulfilled++;
        }

        if (Boolean.TRUE.equals(c.getConsecutiveCourses())) {
            boolean allConsecutive = true;
            Map<Integer, List<Integer>> slotsByDay = new HashMap<>();
            for (SuggestedScheduleDto s : suggested) {
                int day = Integer.parseInt(s.getTimeslot().substring(0, 1));
                int slot = Integer.parseInt(s.getTimeslot().substring(1));
                slotsByDay.computeIfAbsent(day, k -> new ArrayList<>()).add(slot);
            }
            for (List<Integer> slots : slotsByDay.values()) {
                if (slots.size() > 1) {
                    int min = Collections.min(slots);
                    int max = Collections.max(slots);
                    if (max - min + 1 != slots.size()) {
                        allConsecutive = false;
                        break;
                    }
                }
            }
            if (allConsecutive)
                fulfilled++;
        }

        if (unwantedSlots != null && !unwantedSlots.isEmpty()) {
            boolean noUnwantedUsed = suggested.stream()
                    .noneMatch(s -> unwantedSlots.contains(Long.parseLong(s.getTimeslot())));
            if (noUnwantedUsed)
                fulfilled++;
        }

        return fulfilled;
    }

    private int getDayIndex(String day) {
        return switch (day) {
            case "Monday", "Luni" -> 1;
            case "Tuesday", "Marti" -> 2;
            case "Wednesday", "Miercuri" -> 3;
            case "Thursday", "Joi" -> 4;
            case "Friday", "Vineri" -> 5;
            default -> 0;
        };
    }

    private int evaluateSlot(int day, int slot, ProfessorConstraint c, Set<Integer> daysUsed,
            List<SuggestedScheduleDto> suggested) {
        int score = 100;

        if (Boolean.TRUE.equals(c.getOnlyMorning()) && slot > 3) {
            score -= 50;
        }

        if (c.getBlockedDay() != null && !c.getBlockedDay().isEmpty() && day == getDayIndex(c.getBlockedDay())) {
            score -= 1000;
        }

        if (c.getMaxDays() != null && c.getMaxDays() > 0) {
            if (!daysUsed.contains(day) && daysUsed.size() >= c.getMaxDays()) {
                score -= 60;
            }
        }

        if (Boolean.TRUE.equals(c.getConsecutiveCourses())) {
            List<Integer> existingSlotsToday = suggested.stream()
                    .filter(s -> Integer.parseInt(s.getTimeslot().substring(0, 1)) == day)
                    .map(s -> Integer.parseInt(s.getTimeslot().substring(1)))
                    .collect(Collectors.toList());

            if (!existingSlotsToday.isEmpty()) {
                boolean adjacent = existingSlotsToday.contains(slot - 1) || existingSlotsToday.contains(slot + 1);
                if (!adjacent) {
                    score -= 40;
                } else {
                    score += 20;
                }
            }
        }

        return score;
    }

    public List<com.timetabler.dto.UnfulfilledRequestDto> getUnfulfilledRequests() {
        List<Cerere> approvedRequestsWithTimeslot = cerereRepository.findByStatus(StatusCerere.APPROVED).stream()
                .filter(c -> c.getTimeslot() != null && !c.getTimeslot().isEmpty())
                .collect(Collectors.toList());

        List<com.timetabler.dto.UnfulfilledRequestDto> unfulfilled = new ArrayList<>();

        for (Cerere req : approvedRequestsWithTimeslot) {
            if (req.getIdCadruDidactic() == null) continue;

            Set<Long> unwantedSlots = restrictieRepository.findByCadruDidacticId(req.getIdCadruDidactic()).stream()
                    .map(Restrictie::getCodTimeslot)
                    .collect(Collectors.toSet());

            if (unwantedSlots.contains(Long.parseLong(req.getTimeslot()))) {
                String profName = profRepository.findById(req.getIdCadruDidactic())
                        .map(CadruDidactic::getNume).orElse("Unknown");
                
                String discName = req.getIdDisciplina() != null ? 
                    disciplinaRepository.findById(req.getIdDisciplina()).map(Disciplina::getDenumire).orElse("Unknown") : "Unknown";
                
                String targetName = "Unknown";
                if ("SERIES".equals(req.getTip()) && req.getIdSerieGrupa() != null) {
                    targetName = serieRepository.findById(req.getIdSerieGrupa()).map(Serie::getNume).orElse("Unknown");
                } else if ("GROUP".equals(req.getTip()) && req.getIdSerieGrupa() != null) {
                    targetName = grupaRepository.findById(req.getIdSerieGrupa()).map(Grupa::getNume).orElse("Unknown");
                }

                String roomName = req.getIdSala() != null ? 
                    salaRepository.findById(req.getIdSala()).map(Sala::getNume).orElse("Unknown") : "Unknown";

                unfulfilled.add(com.timetabler.dto.UnfulfilledRequestDto.builder()
                        .professorName(profName)
                        .disciplineName(discName)
                        .targetName(targetName)
                        .timeslot(req.getTimeslot())
                        .roomName(roomName)
                        .build());
            }
        }

        return unfulfilled;
    }
}
