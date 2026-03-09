package com.cardemo.controller;

import com.cardemo.dto.BillPaymentRequest;
import com.cardemo.exception.GlobalExceptionHandler;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.service.BillPaymentService;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BillPaymentController.class)
@Import(GlobalExceptionHandler.class)
class BillPaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BillPaymentService billPaymentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    void getBillPaymentDetails_success() throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("acctId", "00000000001");
        result.put("currentBalance", new BigDecimal("1500.00"));
        result.put("activeStatus", "Y");

        when(billPaymentService.getBillPaymentDetails("00000000001")).thenReturn(result);

        mockMvc.perform(get("/api/bill-payments/00000000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acctId").value("00000000001"))
                .andExpect(jsonPath("$.currentBalance").value(1500.00));
    }

    @Test
    @WithMockUser
    void getBillPaymentDetails_notFound() throws Exception {
        when(billPaymentService.getBillPaymentDetails("99999999999"))
                .thenThrow(new ResourceNotFoundException("Account", "acctId", "99999999999"));

        mockMvc.perform(get("/api/bill-payments/99999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void processBillPayment_success() throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "SUCCESS");
        result.put("message", "Bill payment processed successfully");
        result.put("previousBalance", new BigDecimal("1500.00"));
        result.put("newBalance", BigDecimal.ZERO);

        when(billPaymentService.processBillPayment(any(BillPaymentRequest.class))).thenReturn(result);

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        mockMvc.perform(post("/api/bill-payments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    @WithMockUser
    void processBillPayment_pendingConfirmation() throws Exception {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "PENDING_CONFIRMATION");
        result.put("paymentAmount", new BigDecimal("1500.00"));

        when(billPaymentService.processBillPayment(any(BillPaymentRequest.class))).thenReturn(result);

        BillPaymentRequest request = new BillPaymentRequest("00000000001", false);

        mockMvc.perform(post("/api/bill-payments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING_CONFIRMATION"));
    }

    @Test
    @WithMockUser
    void processBillPayment_validationError() throws Exception {
        when(billPaymentService.processBillPayment(any(BillPaymentRequest.class)))
                .thenThrow(new ValidationException("Account is not active"));

        BillPaymentRequest request = new BillPaymentRequest("00000000001", true);

        mockMvc.perform(post("/api/bill-payments")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
