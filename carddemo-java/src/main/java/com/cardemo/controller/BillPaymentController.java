package com.cardemo.controller;

import com.cardemo.dto.BillPaymentRequest;
import com.cardemo.service.BillPaymentService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Bill Payment controller - REST endpoint replacing CICS COBIL00C screen.
 */
@RestController
@RequestMapping("/api/bill-payments")
public class BillPaymentController {

    private final BillPaymentService billPaymentService;

    public BillPaymentController(BillPaymentService billPaymentService) {
        this.billPaymentService = billPaymentService;
    }

    /**
     * GET /api/bill-payments/{acctId} - Get bill payment details.
     * Shows current balance and payment amount preview.
     */
    @GetMapping("/{acctId}")
    public ResponseEntity<Map<String, Object>> getBillPaymentDetails(@PathVariable String acctId) {
        return ResponseEntity.ok(billPaymentService.getBillPaymentDetails(acctId));
    }

    /**
     * POST /api/bill-payments - Process bill payment.
     * Replaces COBIL00C CICS transaction.
     * Supports confirm/reject flow matching COBOL pattern.
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> processBillPayment(
            @RequestBody BillPaymentRequest request) {
        return ResponseEntity.ok(billPaymentService.processBillPayment(request));
    }
}
