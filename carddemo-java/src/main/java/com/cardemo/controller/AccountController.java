package com.cardemo.controller;

import com.cardemo.dto.AccountUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.model.Account;
import com.cardemo.service.AccountService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Account controller - REST endpoints replacing CICS COACTVWC and COACTUPC screens.
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * GET /api/accounts - List accounts with pagination.
     * Replaces COBOL STARTBR/READNEXT account browsing.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<Account>> listAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(accountService.listAccounts(page, size));
    }

    /**
     * GET /api/accounts/{acctId} - View account details.
     * Replaces COACTVWC (Account View) CICS transaction.
     * Returns account + customer + card cross-reference data.
     */
    @GetMapping("/{acctId}")
    public ResponseEntity<Map<String, Object>> viewAccount(@PathVariable String acctId) {
        return ResponseEntity.ok(accountService.viewAccount(acctId));
    }

    /**
     * PUT /api/accounts/{acctId} - Update account.
     * Replaces COACTUPC (Account Update) CICS transaction.
     * Validates dates, SSN, phone, status per COBOL rules.
     */
    @PutMapping("/{acctId}")
    public ResponseEntity<Map<String, Object>> updateAccount(
            @PathVariable String acctId,
            @RequestBody AccountUpdateRequest request) {
        return ResponseEntity.ok(accountService.updateAccount(acctId, request));
    }
}
