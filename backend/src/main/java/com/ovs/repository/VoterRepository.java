package com.ovs.repository;

import com.ovs.model.Voter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VoterRepository extends JpaRepository<Voter, Integer> {
    Optional<Voter> findByVoterIdAndPasswordHash(String voterId, String passwordHash);
    Optional<Voter> findByVoterId(String voterId);
}
