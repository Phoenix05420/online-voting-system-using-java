package com.ovs.repository;

import com.ovs.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Integer> {
    Optional<Admin> findByUsernameAndPasswordHash(String username, String passwordHash);
    Optional<Admin> findByUsername(String username);
}
