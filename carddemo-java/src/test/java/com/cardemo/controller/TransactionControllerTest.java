package com.cardemo.controller;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.TransactionAddRequest;
import com.cardemo.exception.GlobalExceptionHandler;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Transaction;
import com.cardemo.service.TransactionService;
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
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(GlobalExceptionHandler.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void listTransactions_success() throws Exception {
        Transaction tran = new Transaction();
        tran.setTranId("0000000000000001");
        tran.setTranAmt(new BigDecimal("45.67"));

        PagedResponse<Transaction> response = new PagedResponse<>(
                List.of(tran), 0, 10, 1, 1, false, false);
        when(transactionService.listTransactions(null, 0, 10)).thenReturn(response);

        mockMvc.perform(get("/api/transactions")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].tranId").value("0000000000000001"));
    }

    @Test
    @WithMockUser
    void viewTransaction_success() throws Exception {
        Transaction tran = new Transaction();
        tran.setTranId("0000000000000001");
        tran.setTranTypeCd("01");
        tran.setTranAmt(new BigDecimal("45.67"));

        when(transactionService.viewTransaction("0000000000000001")).thenReturn(tran);

        mockMvc.perform(get("/api/transactions/0000000000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tranId").value("0000000000000001"))
                .andExpect(jsonPath("$.tranTypeCd").value("01"));
    }

    @Test
    @WithMockUser
    void addTransaction_success() throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "SUCCESS");
        result.put("message", "Transaction processed successfully");
        when(transactionService.addTransaction(any(TransactionAddRequest.class))).thenReturn(result);

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("4111111111111111");
        request.setTranTypeCd("01");
        request.setTranCatCd(1);
        request.setTranAmt(new BigDecimal("45.67"));
        request.setConfirmed(true);

        mockMvc.perform(post("/api/transactions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    @WithMockUser
    void addTransaction_validationError() throws Exception {
        when(transactionService.addTransaction(any(TransactionAddRequest.class)))
                .thenThrow(new ValidationException("Card Number can NOT be empty..."));

        TransactionAddRequest request = new TransactionAddRequest();
        request.setCardNum("");

        mockMvc.perform(post("/api/transactions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void listByCard_success() throws Exception {
        Transaction tran = new Transaction();
        tran.setTranId("0000000000000001");
        tran.setTranCardNum("4111111111111111");

        when(transactionService.listTransactionsByCard("4111111111111111")).thenReturn(List.of(tran));

        mockMvc.perform(get("/api/transactions/by-card/4111111111111111"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tranId").value("0000000000000001"));
    }
}
