package com.ovs.service;

import com.ovs.model.Candidate;
import com.ovs.model.ElectionSettings;
import com.ovs.model.Vote;
import com.ovs.model.Voter;
import com.ovs.repository.CandidateRepository;
import com.ovs.repository.ElectionSettingsRepository;
import com.ovs.repository.VoteRepository;
import com.ovs.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ElectionService {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private VoterRepository voterRepository;

    @Autowired
    private ElectionSettingsRepository electionSettingsRepository;

    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    public void addCandidate(String fullName, String position, String description) {
        Candidate candidate = new Candidate();
        candidate.setFullName(fullName);
        candidate.setPosition(position);
        candidate.setDescription(description);
        candidateRepository.save(candidate);
    }

    public void deleteCandidate(Integer id) {
        candidateRepository.deleteById(id);
    }

    @Transactional
    public Map<String, Object> castVote(Integer voterDbId, Integer candidateId) {
        Map<String, Object> response = new HashMap<>();
        Optional<Voter> voterOpt = voterRepository.findById(voterDbId);

        if (voterOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Voter not found");
            return response;
        }

        Voter voter = voterOpt.get();
        if (voter.getHasVoted()) {
            response.put("success", false);
            response.put("message", "You have already voted!");
            return response;
        }

        // Check if election is open
        if (!isElectionOpen()) {
            response.put("success", false);
            response.put("message", "The election is currently closed.");
            return response;
        }

        Vote vote = new Vote();
        vote.setVoterId(voterDbId);
        vote.setCandidateId(candidateId);
        voteRepository.save(vote);

        voter.setHasVoted(true);
        voterRepository.save(voter);

        response.put("success", true);
        response.put("message", "Vote cast successfully!");
        return response;
    }

    public boolean isElectionOpen() {
        List<ElectionSettings> settingsList = electionSettingsRepository.findAll();
        if (settingsList.isEmpty()) return true; // Default to open if no settings set

        LocalDateTime now = LocalDateTime.now();
        ElectionSettings settings = settingsList.get(0);
        if (settings.getStartTime() != null && now.isBefore(settings.getStartTime())) return false;
        if (settings.getEndTime() != null && now.isAfter(settings.getEndTime())) return false;
        
        return true;
    }

    public List<Map<String, Object>> getResults() {
        List<ElectionSettings> settingsList = electionSettingsRepository.findAll();
        if (!settingsList.isEmpty() && !settingsList.get(0).isResultsVisible()) {
            return new ArrayList<>(); // Return empty if results are hidden
        }
        
        List<Object[]> results = voteRepository.countVotesByCandidate();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Object[] result : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("candidateName", result[0]);
            map.put("voteCount", result[1]);
            response.add(map);
        }
        return response;
    }

    public void updateSettings(String startTime, String endTime, Boolean resultsVisible) {
        List<ElectionSettings> settingsList = electionSettingsRepository.findAll();
        ElectionSettings settings = settingsList.isEmpty() ? new ElectionSettings() : settingsList.get(0);

        if (startTime != null && !startTime.isEmpty()) {
            settings.setStartTime(LocalDateTime.parse(startTime));
        }
        if (endTime != null && !endTime.isEmpty()) {
            settings.setEndTime(LocalDateTime.parse(endTime));
        }
        if (resultsVisible != null) {
            settings.setResultsVisible(resultsVisible);
        }
        electionSettingsRepository.save(settings);
    }
}
