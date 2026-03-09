package com.cardemo.controller;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.UserAddRequest;
import com.cardemo.dto.UserUpdateRequest;
import com.cardemo.exception.DuplicateResourceException;
import com.cardemo.exception.GlobalExceptionHandler;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.UserSecurity;
import com.cardemo.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void listUsers_success() throws Exception {
        UserSecurity user = new UserSecurity();
        user.setUsrId("USER0001");
        user.setUsrType("U");

        PagedResponse<UserSecurity> response = new PagedResponse<>(
                List.of(user), 0, 10, 1, 1, false, false);
        when(userService.listUsers(null, 0, 10)).thenReturn(response);

        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].usrId").value("USER0001"));
    }

    @Test
    @WithMockUser
    void getUser_success() throws Exception {
        UserSecurity user = new UserSecurity();
        user.setUsrId("USER0001");
        user.setUsrFirstName("FIRST");
        user.setUsrLastName("LAST");
        user.setUsrType("U");

        when(userService.getUser("USER0001")).thenReturn(user);

        mockMvc.perform(get("/api/users/USER0001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usrId").value("USER0001"))
                .andExpect(jsonPath("$.usrFirstName").value("FIRST"));
    }

    @Test
    @WithMockUser
    void getUser_notFound() throws Exception {
        when(userService.getUser("UNKNOWN"))
                .thenThrow(new ResourceNotFoundException("User", "userId", "UNKNOWN"));

        mockMvc.perform(get("/api/users/UNKNOWN"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void addUser_success() throws Exception {
        UserSecurity created = new UserSecurity();
        created.setUsrId("NEWUSER1");
        created.setUsrFirstName("NEW");
        created.setUsrLastName("USER");
        created.setUsrType("U");

        when(userService.addUser(any(UserAddRequest.class))).thenReturn(created);

        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "USER", "PASS1234", "U");

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usrId").value("NEWUSER1"));
    }

    @Test
    @WithMockUser
    void addUser_duplicate() throws Exception {
        when(userService.addUser(any(UserAddRequest.class)))
                .thenThrow(new DuplicateResourceException("User", "userId", "USER0001"));

        UserAddRequest request = new UserAddRequest("USER0001", "NEW", "USER", "PASS1234", "U");

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser
    void addUser_validationError() throws Exception {
        when(userService.addUser(any(UserAddRequest.class)))
                .thenThrow(new ValidationException("User Type must be A (Admin) or U (User)"));

        UserAddRequest request = new UserAddRequest("NEWUSER1", "NEW", "USER", "PASS1234", "X");

        mockMvc.perform(post("/api/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateUser_success() throws Exception {
        UserSecurity updated = new UserSecurity();
        updated.setUsrId("USER0001");
        updated.setUsrFirstName("UPDATED");
        updated.setUsrType("U");

        when(userService.updateUser(eq("USER0001"), any(UserUpdateRequest.class))).thenReturn(updated);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setFirstName("UPDATED");

        mockMvc.perform(put("/api/users/USER0001")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usrFirstName").value("UPDATED"));
    }

    @Test
    @WithMockUser
    void deleteUser_success() throws Exception {
        doNothing().when(userService).deleteUser("USER0001");

        mockMvc.perform(delete("/api/users/USER0001")
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void deleteUser_notFound() throws Exception {
        doThrow(new ResourceNotFoundException("User", "userId", "UNKNOWN"))
                .when(userService).deleteUser("UNKNOWN");

        mockMvc.perform(delete("/api/users/UNKNOWN")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }
}
