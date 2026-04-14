package com.ovs.repository;

import com.ovs.model.ElectionSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ElectionSettingsRepository extends JpaRepository<ElectionSettings, Integer> {
}
