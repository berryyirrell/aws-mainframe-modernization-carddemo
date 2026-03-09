package com.cardemo.service;

import com.cardemo.dto.LoginRequest;
import com.cardemo.dto.LoginResponse;
import com.cardemo.exception.AuthenticationException;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.model.UserSecurity;
import com.cardemo.repository.UserSecurityRepository;
import com.cardemo.validation.CardDemoValidator;
import org.springframework.stereotype.Service;

/**
 * Authentication service - maps to COSGN00C (Sign-On Program).
 * Preserves COBOL sign-on logic:
 * - Validates user ID and password are not blank
 * - Looks up user by ID
 * - Compares password
 * - Returns user type (A=Admin, U=User) for menu display
 */
@Service
public class AuthenticationService {

    private final UserSecurityRepository userSecurityRepository;

    public AuthenticationService(UserSecurityRepository userSecurityRepository) {
        this.userSecurityRepository = userSecurityRepository;
    }

    /**
     * Sign-on validation - mirrors COSGN00C PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. Check USRIDINI (user ID) is not empty -> "User ID can NOT be empty..."
     * 2. Check PWDI (password) is not empty -> "Password can NOT be empty..."
     * 3. READ SEC-USER-FILE using user ID as key
     * 4. If not found -> "User ID / Password is NOT valid..."
     * 5. Compare stored password with input -> if mismatch, same error
     * 6. On success, set CDEMO-SIGNON-SUCCESSFUL to 'Y'
     */
    public LoginResponse authenticate(LoginRequest request) {
        CardDemoValidator.validateRequired(request.getUserId(), "User ID");
        CardDemoValidator.validateRequired(request.getPassword(), "Password");

        UserSecurity user = userSecurityRepository.findById(request.getUserId().trim())
                .orElseThrow(() -> new AuthenticationException("User ID / Password is NOT valid..."));

        if (!request.getPassword().trim().equals(user.getUsrPassword())) {
            throw new AuthenticationException("User ID / Password is NOT valid...");
        }

        return new LoginResponse(
                user.getUsrId(),
                user.getUsrType(),
                user.getUsrFirstName(),
                user.getUsrLastName(),
                "Sign-on successful"
        );
    }
}
