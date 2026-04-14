package com.ovs.controller;

import com.ovs.service.AuthService;
import com.ovs.service.ElectionService;
import com.ovs.repository.VoterRepository;
import com.ovs.repository.CandidateRepository;
import com.ovs.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AuthService authService;

    @Autowired
    private ElectionService electionService;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private VoteRepository voteRepository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String username,
                                                      @RequestParam String password) {
        try {
            Map<String, Object> response = authService.authenticate(username, password);
            if (!"admin".equals(response.get("role"))) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Insufficient privileges");
                return ResponseEntity.status(403).body(error);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Invalid credentials");
            return ResponseEntity.status(401).body(error);
        }
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> dashboard() {
        Map<String, Object> response = new HashMap<>();
        response.put("totalVoters", voterRepository.count());
        response.put("totalCandidates", candidateRepository.count());
        response.put("totalVotes", voteRepository.count());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/voters")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<com.ovs.model.Voter>> getAllVoters() {
        return ResponseEntity.ok(voterRepository.findAll());
    }

    @PostMapping("/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateSettings(
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Boolean resultsVisible) {
        Map<String, Object> response = new HashMap<>();
        try {
            electionService.updateSettings(startTime, endTime, resultsVisible);
            response.put("success", true);
            response.put("message", "Election settings updated successfully.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error updating settings: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/results")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Map<String, Object>>> getResults() {
        return ResponseEntity.ok(electionService.getResults());
    }
}
