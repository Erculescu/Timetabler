package com.timetabler.controller;

import com.timetabler.dto.StressTestResultDto;
import com.timetabler.service.StressTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stress-test")
@RequiredArgsConstructor
public class StressTestController {

    private final StressTestService stressTestService;

    @PostMapping
    public ResponseEntity<StressTestResultDto> runStressTest(
            @RequestParam(defaultValue = "50") int professors,
            @RequestParam(defaultValue = "5") int requestsPerProf,
            @RequestParam(defaultValue = "5") int rooms) {
        
        StressTestResultDto result = stressTestService.runStressTest(professors, requestsPerProf, rooms);
        return ResponseEntity.ok(result);
    }
}
