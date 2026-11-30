package com.example.auth.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postForm(String path, String email, String password) throws Exception {
        return mockMvc.perform(post(path)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .param("email", email)
                .param("password", password));
    }

    @Test
    void registerReturnsCreated() throws Exception {
        postForm("/register", " A@X.com ", "mypassword")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Registration successful"))
                .andExpect(jsonPath("$.email").value("a@x.com"));
    }

    @Test
    void registerRejectsInvalidInput() throws Exception {
        postForm("/register", "not-an-email", "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"))
                .andExpect(jsonPath("$.errors.password").value("Password must be between 8 and 72 characters"));
    }

    @Test
    void registerRejectsMissingFields() throws Exception {
        mockMvc.perform(post("/register").contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Email is required"))
                .andExpect(jsonPath("$.errors.password").value("Password is required"));
    }

    @Test
    void registerRejectsPasswordOver72Characters() throws Exception {
        postForm("/register", "a@x.com", "a".repeat(73))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Password must be between 8 and 72 characters"));
    }

    @Test
    void registerRejectsJsonContentType() throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@x.com\",\"password\":\"mypassword\"}"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("Content-Type must be application/x-www-form-urlencoded"));
    }

    @Test
    void registerRejectsEmailWithoutTld() throws Exception {
        postForm("/register", "iniemail@sssss", "mypassword")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"));
    }

    @Test
    void registerRejectsDuplicateEmail() throws Exception {
        postForm("/register", "a@x.com", "mypassword");

        postForm("/register", "a@x.com", "mypassword")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void registerRejectsDuplicateEmailWithDifferentCase() throws Exception {
        postForm("/register", "a@x.com", "mypassword");

        postForm("/register", "A@X.COM", "mypassword")
                .andExpect(status().isConflict());
    }

    @Test
    void loginRejectsInvalidInput() throws Exception {
        postForm("/login", "not-an-email", "mypassword")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Email must be a valid email address"));
    }

    @Test
    void loginReturnsOk() throws Exception {
        postForm("/register", "a@x.com", "mypassword");

        postForm("/login", "a@x.com", "mypassword")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void loginRejectsWrongPassword() throws Exception {
        postForm("/register", "a@x.com", "mypassword");

        postForm("/login", "a@x.com", "wrongpassword")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }
}
