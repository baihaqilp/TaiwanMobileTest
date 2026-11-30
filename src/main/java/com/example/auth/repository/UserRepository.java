package com.example.auth.repository;

import com.example.auth.model.User;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {

    private final Map<String, User> usersByEmail = new ConcurrentHashMap<>();

    /**
     * Returns false if the email is already taken. The check and insert are atomic,
     * so two concurrent registrations with the same email cannot both succeed.
     */
    public boolean saveIfAbsent(User user) {
        return usersByEmail.putIfAbsent(user.email(), user) == null;
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(usersByEmail.get(email));
    }
}
