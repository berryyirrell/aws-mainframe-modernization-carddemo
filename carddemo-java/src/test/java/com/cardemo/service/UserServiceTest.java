package com.cardemo.service;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.UserAddRequest;
import com.cardemo.dto.UserUpdateRequest;
import com.cardemo.exception.DuplicateResourceException;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.UserSecurity;
import com.cardemo.repository.UserSecurityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserSecurityRepository userSecurityRepository;

    @InjectMocks
    private UserService userService;

    private UserSecurity testUser;

    @BeforeEach
    void setUp() {
        testUser = new UserSecurity();
        testUser.setUsrId("USER0001");
        testUser.setUsrFirstName("FIRST");
        testUser.setUsrLastName("LAST");
        testUser.setUsrPassword("USER0001");
        testUser.setUsrType("U");
    }

    // ========== List Users ==========

    @Test
    void listUsers_noFilter() {
        Page<UserSecurity> page = new PageImpl<>(List.of(testUser));
        when(userSecurityRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<UserSecurity> result = userService.listUsers(null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void listUsers_withStartId() {
        Page<UserSecurity> page = new PageImpl<>(List.of(testUser));
        when(userSecurityRepository.findByUsrIdGreaterThanEqual(eq("USER0001"), any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<UserSecurity> result = userService.listUsers("USER0001", 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    void listUsers_defaultSize() {
        Page<UserSecurity> page = new PageImpl<>(List.of(testUser));
        when(userSecurityRepository.findAll(any(Pageable.class))).thenReturn(page);

        PagedResponse<UserSecurity> result = userService.listUsers(null, 0, 0);
        assertNotNull(result);
    }

    // ========== Get User ==========

    @Test
    void getUser_success() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));

        UserSecurity result = userService.getUser("USER0001");

        assertEquals(testUser, result);
    }

    @Test
    void getUser_notFound() {
        when(userSecurityRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUser("UNKNOWN"));
    }

    @Test
    void getUser_nullId() {
        assertThrows(ValidationException.class,
                () -> userService.getUser(null));
    }

    @Test
    void getUser_blankId() {
        assertThrows(ValidationException.class,
                () -> userService.getUser(""));
    }

    // ========== Add User ==========

    @Test
    void addUser_success() {
        when(userSecurityRepository.findById("NEWUSER1")).thenReturn(Optional.empty());
        when(userSecurityRepository.save(any(UserSecurity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "USER", "PASS1234", "U");

        UserSecurity result = userService.addUser(request);

        assertNotNull(result);
        assertEquals("NEWUSER1", result.getUsrId());
        assertEquals("NEW", result.getUsrFirstName());
        assertEquals("USER", result.getUsrLastName());
        assertEquals("U", result.getUsrType());
        verify(userSecurityRepository).save(any(UserSecurity.class));
    }

    @Test
    void addUser_adminType() {
        when(userSecurityRepository.findById("ADMIN002")).thenReturn(Optional.empty());
        when(userSecurityRepository.save(any(UserSecurity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserAddRequest request = new UserAddRequest("ADMIN002", "ADMIN", "TWO", "ADMIN002", "A");

        UserSecurity result = userService.addUser(request);

        assertEquals("A", result.getUsrType());
    }

    @Test
    void addUser_duplicate() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));

        UserAddRequest request = new UserAddRequest("USER0001", "NEW", "USER", "PASS1234", "U");

        assertThrows(DuplicateResourceException.class,
                () -> userService.addUser(request));
    }

    @Test
    void addUser_emptyUserId() {
        UserAddRequest request = new UserAddRequest("", "NEW", "USER", "PASS1234", "U");

        assertThrows(ValidationException.class,
                () -> userService.addUser(request));
    }

    @Test
    void addUser_emptyFirstName() {
        UserAddRequest request = new UserAddRequest("NEWUSER1", "", "USER", "PASS1234", "U");

        assertThrows(ValidationException.class,
                () -> userService.addUser(request));
    }

    @Test
    void addUser_emptyLastName() {
        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "", "PASS1234", "U");

        assertThrows(ValidationException.class,
                () -> userService.addUser(request));
    }

    @Test
    void addUser_emptyPassword() {
        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "USER", "", "U");

        assertThrows(ValidationException.class,
                () -> userService.addUser(request));
    }

    @Test
    void addUser_invalidUserType() {
        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "USER", "PASS1234", "X");

        assertThrows(ValidationException.class,
                () -> userService.addUser(request));
    }

    @Test
    void addUser_nullUserType() {
        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "USER", "PASS1234", null);

        assertThrows(ValidationException.class,
                () -> userService.addUser(request));
    }

    // ========== Update User ==========

    @Test
    void updateUser_success() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));
        when(userSecurityRepository.save(any(UserSecurity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setFirstName("UPDATED");
        request.setLastName("NAME");

        UserSecurity result = userService.updateUser("USER0001", request);

        assertEquals("UPDATED", result.getUsrFirstName());
        assertEquals("NAME", result.getUsrLastName());
    }

    @Test
    void updateUser_changeType() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));
        when(userSecurityRepository.save(any(UserSecurity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setUserType("A");

        UserSecurity result = userService.updateUser("USER0001", request);

        assertEquals("A", result.getUsrType());
    }

    @Test
    void updateUser_changePassword() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));
        when(userSecurityRepository.save(any(UserSecurity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setPassword("NEWPASS1");

        UserSecurity result = userService.updateUser("USER0001", request);

        assertEquals("NEWPASS1", result.getUsrPassword());
    }

    @Test
    void updateUser_invalidUserType() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));

        UserUpdateRequest request = new UserUpdateRequest();
        request.setUserType("X");

        assertThrows(ValidationException.class,
                () -> userService.updateUser("USER0001", request));
    }

    @Test
    void updateUser_notFound() {
        when(userSecurityRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        UserUpdateRequest request = new UserUpdateRequest();
        request.setFirstName("NEW");

        assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUser("UNKNOWN", request));
    }

    @Test
    void updateUser_nullId() {
        UserUpdateRequest request = new UserUpdateRequest();

        assertThrows(ValidationException.class,
                () -> userService.updateUser(null, request));
    }

    @Test
    void updateUser_blankFields_notUpdated() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));
        when(userSecurityRepository.save(any(UserSecurity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserUpdateRequest request = new UserUpdateRequest();
        // All fields null/blank - nothing changes

        UserSecurity result = userService.updateUser("USER0001", request);

        assertEquals("FIRST", result.getUsrFirstName());
        assertEquals("LAST", result.getUsrLastName());
    }

    // ========== Delete User ==========

    @Test
    void deleteUser_success() {
        when(userSecurityRepository.findById("USER0001")).thenReturn(Optional.of(testUser));

        assertDoesNotThrow(() -> userService.deleteUser("USER0001"));
        verify(userSecurityRepository).delete(testUser);
    }

    @Test
    void deleteUser_notFound() {
        when(userSecurityRepository.findById("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.deleteUser("UNKNOWN"));
    }

    @Test
    void deleteUser_nullId() {
        assertThrows(ValidationException.class,
                () -> userService.deleteUser(null));
    }

    // ========== List All Users ==========

    @Test
    void listAllUsers_success() {
        when(userSecurityRepository.findAll(any(Sort.class))).thenReturn(List.of(testUser));

        List<UserSecurity> result = userService.listAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
    }
}
