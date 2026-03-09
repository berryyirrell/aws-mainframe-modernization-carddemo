package com.cardemo.service;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.UserAddRequest;
import com.cardemo.dto.UserUpdateRequest;
import com.cardemo.exception.DuplicateResourceException;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.model.UserSecurity;
import com.cardemo.repository.UserSecurityRepository;
import com.cardemo.validation.CardDemoValidator;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * User management service - maps to COUSR00C (List), COUSR01C (Add),
 * COUSR02C (Update), COUSR03C (Delete).
 * Preserves all COBOL business logic for user CRUD operations.
 */
@Service
public class UserService {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final UserSecurityRepository userSecurityRepository;

    public UserService(UserSecurityRepository userSecurityRepository) {
        this.userSecurityRepository = userSecurityRepository;
    }

    /**
     * List users with pagination - mirrors COUSR00C.
     * COBOL logic:
     * 1. STARTBR SEC-USER-FILE
     * 2. READNEXT SEC-USER-FILE for forward paging
     * 3. READPREV SEC-USER-FILE for backward paging
     * 4. Display up to 10 users per page
     */
    public PagedResponse<UserSecurity> listUsers(String startUserId, int page, int size) {
        if (size <= 0) size = DEFAULT_PAGE_SIZE;

        Page<UserSecurity> userPage;
        if (startUserId != null && !startUserId.isBlank()) {
            userPage = userSecurityRepository.findByUsrIdGreaterThanEqual(
                    startUserId, PageRequest.of(page, size, Sort.by("usrId")));
        } else {
            userPage = userSecurityRepository.findAll(
                    PageRequest.of(page, size, Sort.by("usrId")));
        }

        return new PagedResponse<>(
                userPage.getContent(),
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.hasNext(),
                userPage.hasPrevious()
        );
    }

    /**
     * Get user by ID - mirrors COUSR02C/COUSR03C initial read.
     * COBOL: READ SEC-USER-FILE using user ID as key
     */
    public UserSecurity getUser(String userId) {
        CardDemoValidator.validateRequired(userId, "User ID");
        return userSecurityRepository.findById(userId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));
    }

    /**
     * Add new user - mirrors COUSR01C PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. Validate User ID not blank
     * 2. Validate First Name not blank
     * 3. Validate Last Name not blank
     * 4. Validate Password not blank
     * 5. Validate User Type is 'A' or 'U'
     * 6. Check user ID doesn't already exist (READ SEC-USER-FILE)
     * 7. If exists -> "User ID already exists..."
     * 8. WRITE SEC-USER-REC
     */
    @Transactional
    public UserSecurity addUser(UserAddRequest request) {
        CardDemoValidator.validateRequired(request.getUserId(), "User ID");
        CardDemoValidator.validateRequired(request.getFirstName(), "First Name");
        CardDemoValidator.validateRequired(request.getLastName(), "Last Name");
        CardDemoValidator.validateRequired(request.getPassword(), "Password");
        CardDemoValidator.validateUserType(request.getUserType());

        // Check for duplicate - mirrors COBOL READ SEC-USER-FILE check
        if (userSecurityRepository.findById(request.getUserId().trim()).isPresent()) {
            throw new DuplicateResourceException("User", "userId", request.getUserId());
        }

        UserSecurity user = new UserSecurity();
        user.setUsrId(request.getUserId().trim());
        user.setUsrFirstName(request.getFirstName().trim());
        user.setUsrLastName(request.getLastName().trim());
        user.setUsrPassword(request.getPassword().trim());
        user.setUsrType(request.getUserType().trim());

        return userSecurityRepository.save(user);
    }

    /**
     * Update user - mirrors COUSR02C PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. READ SEC-USER-FILE with UPDATE option
     * 2. Validate changed fields
     * 3. REWRITE SEC-USER-REC
     */
    @Transactional
    public UserSecurity updateUser(String userId, UserUpdateRequest request) {
        CardDemoValidator.validateRequired(userId, "User ID");

        UserSecurity user = userSecurityRepository.findById(userId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        if (request.getFirstName() != null && !request.getFirstName().isBlank()) {
            user.setUsrFirstName(request.getFirstName().trim());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setUsrLastName(request.getLastName().trim());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setUsrPassword(request.getPassword().trim());
        }
        if (request.getUserType() != null && !request.getUserType().isBlank()) {
            CardDemoValidator.validateUserType(request.getUserType());
            user.setUsrType(request.getUserType().trim());
        }

        return userSecurityRepository.save(user);
    }

    /**
     * Delete user - mirrors COUSR03C PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. READ SEC-USER-FILE
     * 2. DELETE SEC-USER-FILE
     */
    @Transactional
    public void deleteUser(String userId) {
        CardDemoValidator.validateRequired(userId, "User ID");

        UserSecurity user = userSecurityRepository.findById(userId.trim())
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        userSecurityRepository.delete(user);
    }

    /**
     * List all users (without pagination).
     */
    public List<UserSecurity> listAllUsers() {
        return userSecurityRepository.findAll(Sort.by("usrId"));
    }
}
