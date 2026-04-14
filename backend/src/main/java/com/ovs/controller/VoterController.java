package com.ovs.controller;

import com.ovs.service.AuthService;
import com.ovs.service.ElectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/voter")
public class VoterController {

    @Autowired
    private AuthService authService;

    @Autowired
    private ElectionService electionService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestParam String username,
                                                      @RequestParam String password) {
        try {
            Map<String, Object> response = authService.authenticate(username, password);
            if (!"voter".equals(response.get("role"))) {
                Map<String, Object> error = new HashMap<>();
                error.put("success", false);
                error.put("message", "Invalid Voter ID");
                return ResponseEntity.status(403).body(error);
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Invalid Voter ID or Password");
            return ResponseEntity.status(401).body(error);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestParam String voterId,
                                                         @RequestParam String fullName,
                                                         @RequestParam String password) {
        Map<String, Object> response = authService.registerVoter(voterId, fullName, password);
        if (!(Boolean) response.get("success")) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/vote")
    @PreAuthorize("hasRole('VOTER')")
    public ResponseEntity<Map<String, Object>> vote(@RequestParam Integer voterDbId,
                                                     @RequestParam Integer candidateId) {
        Map<String, Object> response = electionService.castVote(voterDbId, candidateId);
        if (!(Boolean) response.get("success")) {
            return ResponseEntity.badRequest().body(response);
        }
        return ResponseEntity.ok(response);
    }
}
