package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.models.User;
import com.henrikac.heartbeatmonitor.repositories.UserRepository;
import com.henrikac.heartbeatmonitor.security.AuthenticatedUser;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@NullMarked
@Service
public class DatabaseUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public DatabaseUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        User user = this.userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(email));

        return new AuthenticatedUser(user);
    }
}

