package com.ovs.controller;

import com.ovs.model.Candidate;
import com.ovs.service.ElectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Autowired
    private ElectionService electionService;

    @GetMapping
    public List<Candidate> getAllCandidates() {
        return electionService.getAllCandidates();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> addCandidate(@RequestParam String fullName,
                                                             @RequestParam String position,
                                                             @RequestParam(required = false) String description) {
        Map<String, Object> response = new HashMap<>();
        try {
            electionService.addCandidate(fullName, position, description);
            response.put("success", true);
            response.put("message", "Candidate added successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error adding candidate: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteCandidate(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            electionService.deleteCandidate(id);
            response.put("success", true);
            response.put("message", "Candidate deleted");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error deleting candidate: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
