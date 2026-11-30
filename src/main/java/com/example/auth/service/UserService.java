package com.example.auth.service;

import com.example.auth.exception.EmailAlreadyExistsException;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String email, String password) {
        User user = new User(email, passwordEncoder.encode(password));
        if (!userRepository.saveIfAbsent(user)) {
            throw new EmailAlreadyExistsException();
        }
        return user;
    }

    // Unknown email and wrong password raise the same error so callers
    // cannot probe which emails are registered.
    public User login(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> passwordEncoder.matches(password, user.passwordHash()))
                .orElseThrow(InvalidCredentialsException::new);
    }
}
