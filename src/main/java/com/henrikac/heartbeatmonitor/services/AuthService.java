package com.henrikac.heartbeatmonitor.services;

import com.henrikac.heartbeatmonitor.dtos.SignupForm;
import com.henrikac.heartbeatmonitor.exceptions.UserAlreadyExistsException;
import com.henrikac.heartbeatmonitor.models.User;
import com.henrikac.heartbeatmonitor.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;

    private final UserRepository userRepository;

    public AuthService(
            PasswordEncoder passwordEncoder,
            UserRepository userRepository
    ) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    public void register(SignupForm form) throws UserAlreadyExistsException {
        if (this.userRepository.findByEmail(form.email()).isPresent()) {
            throw new UserAlreadyExistsException("A user with this email already exists");
        }

        User user = new User();
        user.setEmail(form.email());
        user.setPassword(this.passwordEncoder.encode(form.password()));

        this.userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return this.userRepository.findByEmail(email);
    }
}
