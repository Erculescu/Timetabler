package com.timetabler.controller;

import com.timetabler.model.Cerere;
import com.timetabler.model.CerereSwap;
import com.timetabler.service.RequestService;
import com.timetabler.service.SwapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professor")
@PreAuthorize("hasRole('PROFESSOR')")
@RequiredArgsConstructor
public class ProfessorController {

    private final RequestService requestService;
    private final SwapService swapService;

    @GetMapping("/requests")
    public ResponseEntity<List<Cerere>> getAllRequests(Authentication authentication) {
        System.out.println("ProfessorController: Getting requests for user: " + authentication.getName());
        List<Cerere> requests = requestService.getRequestsForProfessor(authentication.getName());
        System.out.println("ProfessorController: Found " + requests.size() + " requests.");
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/requests/approved")
    public ResponseEntity<List<Cerere>> getApprovedRequests() {
        return ResponseEntity.ok(requestService.getApprovedRequests());
    }

    @PostMapping("/swaps")
    public ResponseEntity<CerereSwap> createSwapRequest(@RequestParam Long fromId, @RequestParam Long toId) {
        // Logic to verify ownership of fromId should be here
        return ResponseEntity.ok(swapService.createSwapRequest(fromId, toId));
    }

    @GetMapping("/swaps/incoming")
    public ResponseEntity<List<CerereSwap>> getIncomingSwaps(Authentication authentication) {
        return ResponseEntity.ok(swapService.getIncomingSwaps(authentication.getName()));
    }

    @PostMapping("/swaps/{id}/accept")
    public ResponseEntity<CerereSwap> acceptSwap(@PathVariable Long id) {
        return ResponseEntity.ok(swapService.acceptSwapByProfessor(id));
    }

    @GetMapping("/debug/fix")
    public ResponseEntity<String> fixData(Authentication authentication) {
        return ResponseEntity.ok(requestService.fixData(authentication.getName()));
    }

    @PostMapping("/requests/{id}/approve")
    public ResponseEntity<Cerere> approveRequest(@PathVariable Long id, @RequestParam(required = false) Long idSala,
            @RequestParam(required = false) String timeslot) {
        return ResponseEntity.ok(requestService.approveRequest(id, idSala, timeslot));
    }

    @PostMapping("/requests/{id}/reject")
    public ResponseEntity<Cerere> rejectRequest(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.rejectRequest(id));
    }

    @GetMapping("/rooms")
    public ResponseEntity<List<com.timetabler.model.Sala>> getAllRooms() {
        return ResponseEntity.ok(requestService.getAllRooms());
    }

    // Additional endpoints for viewing schedule etc.
}
