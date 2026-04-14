package com.ovs.controller;

import com.ovs.model.ElectionSettings;
import com.ovs.repository.ElectionSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private ElectionSettingsRepository electionSettingsRepository;

    @GetMapping("/time")
    public ResponseEntity<ElectionSettings> getElectionTime() {
        List<ElectionSettings> settings = electionSettingsRepository.findAll();
        if (settings.isEmpty()) {
            return ResponseEntity.ok(new ElectionSettings());
        }
        return ResponseEntity.ok(settings.get(0));
    }
}
