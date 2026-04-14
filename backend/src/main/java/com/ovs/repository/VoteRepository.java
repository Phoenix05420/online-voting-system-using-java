package com.ovs.repository;

import com.ovs.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface VoteRepository extends JpaRepository<Vote, Integer> {
    @Query("SELECT c.fullName, COUNT(v) FROM Vote v, Candidate c WHERE v.candidateId = c.id GROUP BY c.fullName")
    List<Object[]> countVotesByCandidate();
}
