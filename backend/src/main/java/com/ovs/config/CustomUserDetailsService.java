package com.ovs.config;

import com.ovs.model.Admin;
import com.ovs.model.Voter;
import com.ovs.repository.AdminRepository;
import com.ovs.repository.VoterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private VoterRepository voterRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Try to find in admins first
        Optional<Admin> admin = adminRepository.findByUsername(username);
        if (admin.isPresent()) {
            return new User(admin.get().getUsername(), admin.get().getPasswordHash(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN")));
        }

        // Try to find in voters (using voterId as username)
        Optional<Voter> voter = voterRepository.findByVoterId(username);
        if (voter.isPresent()) {
            return new User(voter.get().getVoterId(), voter.get().getPasswordHash(),
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_VOTER")));
        }

        throw new UsernameNotFoundException("User not found with username: " + username);
    }
}
