package com.cardemo.controller;

import com.cardemo.dto.PagedResponse;
import com.cardemo.dto.TransactionAddRequest;
import com.cardemo.model.Transaction;
import com.cardemo.service.TransactionService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Transaction controller - REST endpoints replacing CICS COTRN00C, COTRN01C, COTRN02C screens.
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * GET /api/transactions - List transactions with pagination.
     * Replaces COTRN00C (Transaction List) CICS transaction.
     * Supports forward/backward browsing via startTranId parameter.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<Transaction>> listTransactions(
            @RequestParam(required = false) String startTranId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(transactionService.listTransactions(startTranId, page, size));
    }

    /**
     * GET /api/transactions/{tranId} - View transaction details.
     * Replaces COTRN01C (Transaction View) CICS transaction.
     */
    @GetMapping("/{tranId}")
    public ResponseEntity<Transaction> viewTransaction(@PathVariable String tranId) {
        return ResponseEntity.ok(transactionService.viewTransaction(tranId));
    }

    /**
     * POST /api/transactions - Add new transaction.
     * Replaces COTRN02C (Transaction Add) CICS transaction.
     * Supports two-phase: preview (confirmed=false) and commit (confirmed=true).
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addTransaction(
            @RequestBody TransactionAddRequest request) {
        return ResponseEntity.ok(transactionService.addTransaction(request));
    }

    /**
     * GET /api/transactions/by-card/{cardNum} - List transactions by card.
     */
    @GetMapping("/by-card/{cardNum}")
    public ResponseEntity<List<Transaction>> listByCard(@PathVariable String cardNum) {
        return ResponseEntity.ok(transactionService.listTransactionsByCard(cardNum));
    }
}
