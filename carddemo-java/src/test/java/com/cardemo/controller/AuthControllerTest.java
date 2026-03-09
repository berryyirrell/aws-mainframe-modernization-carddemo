package com.cardemo.controller;

import com.cardemo.dto.LoginRequest;
import com.cardemo.dto.LoginResponse;
import com.cardemo.exception.AuthenticationException;
import com.cardemo.exception.GlobalExceptionHandler;
import com.cardemo.exception.ValidationException;
import com.cardemo.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationService authenticationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void login_success() throws Exception {
        LoginResponse response = new LoginResponse("ADMIN001", "A", "ADMIN", "USER", "Sign-on successful");
        when(authenticationService.authenticate(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("ADMIN001", "ADMIN001"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("ADMIN001"))
                .andExpect(jsonPath("$.userType").value("A"))
                .andExpect(jsonPath("$.firstName").value("ADMIN"))
                .andExpect(jsonPath("$.lastName").value("USER"));
    }

    @Test
    @WithMockUser
    void login_invalidCredentials() throws Exception {
        when(authenticationService.authenticate(any(LoginRequest.class)))
                .thenThrow(new AuthenticationException("User ID / Password is NOT valid..."));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("UNKNOWN", "WRONG"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("User ID / Password is NOT valid..."));
    }

    @Test
    @WithMockUser
    void login_emptyUserId() throws Exception {
        when(authenticationService.authenticate(any(LoginRequest.class)))
                .thenThrow(new ValidationException("User ID can NOT be empty..."));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("", "pass"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("User ID can NOT be empty..."));
    }
}
