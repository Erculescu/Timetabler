package com.timetabler.controller;

import com.timetabler.model.Cerere;
import com.timetabler.model.CerereSwap;
import com.timetabler.service.RequestService;
import com.timetabler.service.SwapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretary")
@PreAuthorize("hasRole('SECRETARY')")
@RequiredArgsConstructor
public class SecretaryController {

    private final RequestService requestService;
    private final SwapService swapService;
    private final com.timetabler.service.SuggestionService suggestionService;

    @PostMapping("/requests")
    public ResponseEntity<Cerere> createRequest(@RequestBody Cerere cerere) {
        // Secretary creates requests, maybe without a professor initially or explicitly
        // set
        // For now, passing null as username implies no auto-link to logged in user
        return ResponseEntity.ok(requestService.createCerere(cerere, null));
    }

    @GetMapping("/swaps")
    public ResponseEntity<List<CerereSwap>> getAllSwaps() {
        return ResponseEntity.ok(swapService.getAllSwaps());
    }

    @PostMapping("/generate-suggestions")
    public ResponseEntity<?> generateSuggestions() {
        try {
            suggestionService.generateGlobalSuggestions();
            return ResponseEntity.ok().body("Orarul sugerat a fost generat cu succes pentru toți profesorii.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/swaps/{id}/approve")
    public ResponseEntity<CerereSwap> approveSwap(@PathVariable Long id) {
        return ResponseEntity.ok(swapService.approveSwap(id));
    }

    @PostMapping("/swaps/{id}/reject")
    public ResponseEntity<CerereSwap> rejectSwap(@PathVariable Long id) {
        return ResponseEntity.ok(swapService.rejectSwap(id));
    }

    @GetMapping("/disciplines")
    public ResponseEntity<List<com.timetabler.model.Disciplina>> getAllDisciplines() {
        return ResponseEntity.ok(requestService.getAllDisciplines());
    }

    @GetMapping("/series")
    public ResponseEntity<List<com.timetabler.model.Serie>> getAllSeries() {
        return ResponseEntity.ok(requestService.getAllSeries());
    }

    @GetMapping("/groups")
    public ResponseEntity<List<com.timetabler.model.Grupa>> getAllGroups() {
        return ResponseEntity.ok(requestService.getAllGroups());
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<com.timetabler.model.Sala>> getAllRooms() {
        return ResponseEntity.ok(requestService.getAllRooms());
    }

    @GetMapping("/professors")
    public ResponseEntity<List<com.timetabler.model.CadruDidactic>> getAllProfessors() {
        return ResponseEntity.ok(requestService.getAllProfessors());
    }

    @GetMapping("/unfulfilled-requests")
    public ResponseEntity<List<com.timetabler.dto.UnfulfilledRequestDto>> getUnfulfilledRequests() {
        return ResponseEntity.ok(suggestionService.getUnfulfilledRequests());
    }
}
