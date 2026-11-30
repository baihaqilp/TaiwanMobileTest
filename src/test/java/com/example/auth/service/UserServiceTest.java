package com.example.auth.service;

import com.example.auth.exception.EmailAlreadyExistsException;
import com.example.auth.exception.InvalidCredentialsException;
import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(new UserRepository(), new BCryptPasswordEncoder());
    }

    @Test
    void registerStoresHashedPassword() {
        User user = userService.register("a@x.com", "mypassword");

        assertThat(user.passwordHash()).isNotEqualTo("mypassword").startsWith("$2");
    }

    @Test
    void registerRejectsDuplicateEmail() {
        userService.register("a@x.com", "mypassword");

        assertThatThrownBy(() -> userService.register("a@x.com", "otherpassword"))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    void loginSucceedsWithCorrectPassword() {
        userService.register("a@x.com", "mypassword");

        assertThat(userService.login("a@x.com", "mypassword").email()).isEqualTo("a@x.com");
    }

    @Test
    void loginFailsWithWrongPassword() {
        userService.register("a@x.com", "mypassword");

        assertThatThrownBy(() -> userService.login("a@x.com", "wrongpassword"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void loginFailsWithUnknownEmail() {
        assertThatThrownBy(() -> userService.login("nobody@x.com", "mypassword"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
