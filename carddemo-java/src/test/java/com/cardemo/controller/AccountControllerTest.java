package com.cardemo.controller;

import com.cardemo.dto.AccountUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.exception.GlobalExceptionHandler;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Account;
import com.cardemo.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
@Import(GlobalExceptionHandler.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void listAccounts_success() throws Exception {
        Account account = new Account();
        account.setAcctId("00000000001");
        account.setActiveStatus("Y");

        PagedResponse<Account> response = new PagedResponse<>(
                List.of(account), 0, 10, 1, 1, false, false);
        when(accountService.listAccounts(0, 10)).thenReturn(response);

        mockMvc.perform(get("/api/accounts")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].acctId").value("00000000001"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser
    void viewAccount_success() throws Exception {
        Account account = new Account();
        account.setAcctId("00000000001");
        account.setActiveStatus("Y");
        account.setCurrentBalance(new BigDecimal("1500.00"));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("account", account);
        when(accountService.viewAccount("00000000001")).thenReturn(result);

        mockMvc.perform(get("/api/accounts/00000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account.acctId").value("00000000001"));
    }

    @Test
    @WithMockUser
    void viewAccount_notFound() throws Exception {
        when(accountService.viewAccount("99999999999"))
                .thenThrow(new ResourceNotFoundException("Account", "acctId", "99999999999"));

        mockMvc.perform(get("/api/accounts/99999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void viewAccount_invalidId() throws Exception {
        when(accountService.viewAccount("ABC"))
                .thenThrow(new ValidationException("Account ID must be Numeric..."));

        mockMvc.perform(get("/api/accounts/ABC"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void updateAccount_success() throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Account updated successfully");
        when(accountService.updateAccount(eq("00000000001"), any(AccountUpdateRequest.class)))
                .thenReturn(result);

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setActiveStatus("N");

        mockMvc.perform(put("/api/accounts/00000000001")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Account updated successfully"));
    }

    @Test
    @WithMockUser
    void updateAccount_validationError() throws Exception {
        when(accountService.updateAccount(eq("00000000001"), any(AccountUpdateRequest.class)))
                .thenThrow(new ValidationException("Account status must be Y or N"));

        AccountUpdateRequest request = new AccountUpdateRequest();
        request.setActiveStatus("X");

        mockMvc.perform(put("/api/accounts/00000000001")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Account status must be Y or N"));
    }
}
