package com.cardemo.service;

import com.cardemo.dto.LoginRequest;
import com.cardemo.dto.LoginResponse;
import com.cardemo.exception.AuthenticationException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.UserSecurity;
import com.cardemo.repository.UserSecurityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserSecurityRepository userSecurityRepository;

    @InjectMocks
    private AuthenticationService authenticationService;

    private UserSecurity testUser;

    @BeforeEach
    void setUp() {
        testUser = new UserSecurity();
        testUser.setUsrId("ADMIN001");
        testUser.setUsrFirstName("ADMIN");
        testUser.setUsrLastName("USER");
        testUser.setUsrPassword("ADMIN001");
        testUser.setUsrType("A");
    }

    @Test
    void authenticate_success() {
        when(userSecurityRepository.findById("ADMIN001")).thenReturn(Optional.of(testUser));

        LoginResponse response = authenticationService.authenticate(
                new LoginRequest("ADMIN001", "ADMIN001"));

        assertEquals("ADMIN001", response.getUserId());
        assertEquals("A", response.getUserType());
        assertEquals("ADMIN", response.getFirstName());
        assertEquals("USER", response.getLastName());
        assertNotNull(response.getMessage());
    }

    @Test
    void authenticate_userNotFound() {
        when(userSecurityRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authenticationService.authenticate(new LoginRequest("UNKNOWN", "pass")));
        assertEquals("User ID / Password is NOT valid...", ex.getMessage());
    }

    @Test
    void authenticate_wrongPassword() {
        when(userSecurityRepository.findById("ADMIN001")).thenReturn(Optional.of(testUser));

        AuthenticationException ex = assertThrows(AuthenticationException.class,
                () -> authenticationService.authenticate(new LoginRequest("ADMIN001", "WRONG")));
        assertEquals("User ID / Password is NOT valid...", ex.getMessage());
    }

    @Test
    void authenticate_emptyUserId() {
        assertThrows(ValidationException.class,
                () -> authenticationService.authenticate(new LoginRequest("", "pass")));
    }

    @Test
    void authenticate_emptyPassword() {
        assertThrows(ValidationException.class,
                () -> authenticationService.authenticate(new LoginRequest("ADMIN001", "")));
    }

    @Test
    void authenticate_nullUserId() {
        assertThrows(ValidationException.class,
                () -> authenticationService.authenticate(new LoginRequest(null, "pass")));
    }

    @Test
    void authenticate_nullPassword() {
        assertThrows(ValidationException.class,
                () -> authenticationService.authenticate(new LoginRequest("ADMIN001", null)));
    }

    @Test
    void authenticate_regularUser() {
        UserSecurity regularUser = new UserSecurity();
        regularUser.setUsrId("USER0001");
        regularUser.setUsrFirstName("FIRST");
        regularUser.setUsrLastName("LAST");
        regularUser.setUsrPassword("USER0001");
        regularUser.setUsrType("U");

        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(regularUser));

        LoginResponse response = authenticationService.authenticate(
                new LoginRequest("USER0001", "USER0001"));

        assertEquals("U", response.getUserType());
    }
}
