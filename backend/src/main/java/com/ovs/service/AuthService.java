package com.ovs.service;

import com.ovs.config.JwtUtil;
import com.ovs.model.Admin;
import com.ovs.model.Voter;
import com.ovs.repository.AdminRepository;
import com.ovs.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Map<String, Object> authenticate(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        final UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        final String token = jwtUtil.generateToken(userDetails);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("token", token);
        response.put("username", username);

        // Fetch additional info based on role
        Optional<Admin> admin = adminRepository.findByUsername(username);
        if (admin.isPresent()) {
            response.put("role", "admin");
        } else {
            Optional<Voter> voter = voterRepository.findByVoterId(username);
            if (voter.isPresent()) {
                response.put("role", "voter");
                response.put("fullName", voter.get().getFullName());
                response.put("hasVoted", voter.get().getHasVoted());
                response.put("dbId", voter.get().getId());
            }
        }
        return response;
    }

    public Map<String, Object> registerVoter(String voterId, String fullName, String password) {
        Map<String, Object> response = new HashMap<>();
        if (voterRepository.findByVoterId(voterId).isPresent()) {
            response.put("success", false);
            response.put("message", "Voter ID already exists");
            return response;
        }

        Voter voter = new Voter();
        voter.setVoterId(voterId);
        voter.setFullName(fullName);
        voter.setPasswordHash(passwordEncoder.encode(password));
        voter.setHasVoted(false);
        voterRepository.save(voter);

        response.put("success", true);
        response.put("message", "Registration successful!");
        return response;
    }
}
