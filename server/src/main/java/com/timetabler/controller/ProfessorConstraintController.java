package com.timetabler.controller;

import com.timetabler.dto.ProfessorConstraintDto;
import com.timetabler.dto.SuggestionResponseDto;
import com.timetabler.model.CadruDidactic;
import com.timetabler.model.ProfessorConstraint;
import com.timetabler.model.Restrictie;
import com.timetabler.repository.CadruDidacticRepository;
import com.timetabler.repository.ProfessorConstraintRepository;
import com.timetabler.repository.RestrictieRepository;
import com.timetabler.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professor")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequiredArgsConstructor
public class ProfessorConstraintController {

    private final ProfessorConstraintRepository constraintRepository;
    private final RestrictieRepository restrictieRepository;
    private final CadruDidacticRepository profRepository;
    private final SuggestionService suggestionService;

    @GetMapping("/constraints")
    public ResponseEntity<ProfessorConstraintDto> getConstraints(Authentication authentication) {
        String username = authentication.getName();
        var optionalProf = profRepository.findByUser_Username(username);

        if (optionalProf.isPresent()) {
            CadruDidactic prof = optionalProf.get();
            ProfessorConstraint constraint = constraintRepository.findByCadruDidacticId(prof.getId()).orElse(new ProfessorConstraint());
            List<Long> unwantedSlots = restrictieRepository.findByCadruDidacticId(prof.getId()).stream()
                    .map(Restrictie::getCodTimeslot)
                    .toList();

            return ResponseEntity.ok(ProfessorConstraintDto.builder()
                    .id(constraint.getId())
                    .onlyMorning(constraint.getOnlyMorning())
                    .consecutiveCourses(constraint.getConsecutiveCourses())
                    .maxDays(constraint.getMaxDays())
                    .blockedDay(constraint.getBlockedDay())
                    .unwantedSlots(unwantedSlots)
                    .build());
        }

        return ResponseEntity.ok(new ProfessorConstraintDto());
    }

    @PostMapping("/constraints")
    public ResponseEntity<ProfessorConstraintDto> saveConstraints(Authentication authentication,
            @RequestBody ProfessorConstraintDto constraintsDto) {
        String username = authentication.getName();
        CadruDidactic prof = profRepository.findByUser_Username(username)
                .orElseThrow(() -> new RuntimeException("Professor not found"));

        // Save constraints
        ProfessorConstraint existing = constraintRepository.findByCadruDidacticId(prof.getId()).orElse(null);
        if (existing != null) {
            existing.setOnlyMorning(constraintsDto.getOnlyMorning());
            existing.setConsecutiveCourses(constraintsDto.getConsecutiveCourses());
            existing.setMaxDays(constraintsDto.getMaxDays());
            existing.setBlockedDay(constraintsDto.getBlockedDay());
            constraintRepository.save(existing);
        } else {
            ProfessorConstraint newConstraint = new ProfessorConstraint();
            newConstraint.setCadruDidactic(prof);
            newConstraint.setOnlyMorning(constraintsDto.getOnlyMorning());
            newConstraint.setConsecutiveCourses(constraintsDto.getConsecutiveCourses());
            newConstraint.setMaxDays(constraintsDto.getMaxDays());
            newConstraint.setBlockedDay(constraintsDto.getBlockedDay());
            constraintRepository.save(newConstraint);
        }

        // Save unwanted slots
        restrictieRepository.deleteByCadruDidacticId(prof.getId());
        if (constraintsDto.getUnwantedSlots() != null && !constraintsDto.getUnwantedSlots().isEmpty()) {
            List<Restrictie> restrictii = constraintsDto.getUnwantedSlots().stream()
                    .map(slot -> Restrictie.builder()
                            .cadruDidactic(prof)
                            .codTimeslot(slot)
                            .build())
                    .toList();
            restrictieRepository.saveAll(restrictii);
        }

        return getConstraints(authentication);
    }

    @GetMapping("/suggest-timetable")
    public ResponseEntity<SuggestionResponseDto> suggestTimetable(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(suggestionService.suggestTimetable(username));
    }
}
