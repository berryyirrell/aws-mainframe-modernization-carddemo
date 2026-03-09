package com.cardemo.service;

import com.cardemo.dto.AccountUpdateRequest;
import com.cardemo.dto.PagedResponse;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Account;
import com.cardemo.model.CardXref;
import com.cardemo.model.Customer;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.CardXrefRepository;
import com.cardemo.repository.CustomerRepository;
import com.cardemo.validation.CardDemoValidator;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Account service - maps to COACTVWC (View Account) and COACTUPC (Update Account).
 * Preserves all COBOL business logic for account operations including
 * cross-reference lookups, validation, and account+customer updates.
 */
@Service
public class AccountService {

    private static final int DEFAULT_PAGE_SIZE = 10;

    private final AccountRepository accountRepository;
    private final CardXrefRepository cardXrefRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository,
                          CardXrefRepository cardXrefRepository,
                          CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.cardXrefRepository = cardXrefRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * View account details - mirrors COACTVWC PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. Validate acctId is numeric and non-blank
     * 2. Read ACCT-FILE using acctId as key
     * 3. Read CXREF file to get custId for this account
     * 4. Read CUST-FILE using custId
     * 5. Return combined account + customer data
     */
    public Map<String, Object> viewAccount(String acctId) {
        CardDemoValidator.validateAccountId(acctId);

        Account account = accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "acctId", acctId));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("account", account);

        // Cross-reference lookup: CXREF -> custId -> customer
        // Mirrors COBOL STARTBR CCXREF and READ CCXREF
        List<CardXref> xrefs = cardXrefRepository.findAllByXrefAcctId(acctId);
        if (!xrefs.isEmpty()) {
            CardXref xref = xrefs.get(0);
            result.put("cardXref", xref);

            customerRepository.findById(xref.getXrefCustId())
                    .ifPresent(customer -> result.put("customer", customer));
        }

        return result;
    }

    /**
     * Get all accounts with pagination - mirrors COBOL STARTBR/READNEXT pattern.
     */
    public PagedResponse<Account> listAccounts(int page, int size) {
        if (size <= 0) size = DEFAULT_PAGE_SIZE;
        Page<Account> accountPage = accountRepository.findAll(
                PageRequest.of(page, size, Sort.by("acctId")));

        return new PagedResponse<>(
                accountPage.getContent(),
                accountPage.getNumber(),
                accountPage.getSize(),
                accountPage.getTotalElements(),
                accountPage.getTotalPages(),
                accountPage.hasNext(),
                accountPage.hasPrevious()
        );
    }

    /**
     * Update account - mirrors COACTUPC PROCESS-ENTER-KEY.
     * COBOL logic preserves:
     * 1. Read current account record (READ ACCTFILE UPDATE)
     * 2. Validate all changed fields
     * 3. Validate dates (YYYY-MM-DD with leap year checks)
     * 4. Validate account status (Y/N)
     * 5. Validate amounts are numeric
     * 6. Update account record (REWRITE ACCT-REC)
     * 7. If customer fields changed, validate and update customer record
     * 8. Validate SSN (3-2-4 format with part restrictions)
     * 9. Validate phone ((999)999-9999)
     */
    @Transactional
    public Map<String, Object> updateAccount(String acctId, AccountUpdateRequest request) {
        CardDemoValidator.validateAccountId(acctId);

        Account account = accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "acctId", acctId));

        // Validate and update account fields
        if (request.getActiveStatus() != null) {
            CardDemoValidator.validateAccountStatus(request.getActiveStatus());
            account.setActiveStatus(request.getActiveStatus());
        }
        if (request.getCurrentBalance() != null) {
            account.setCurrentBalance(request.getCurrentBalance());
        }
        if (request.getCreditLimit() != null) {
            account.setCreditLimit(request.getCreditLimit());
        }
        if (request.getCashCreditLimit() != null) {
            account.setCashCreditLimit(request.getCashCreditLimit());
        }
        if (request.getOpenDate() != null) {
            CardDemoValidator.validateDate(request.getOpenDate(), "Open Date");
            account.setOpenDate(request.getOpenDate());
        }
        if (request.getExpirationDate() != null) {
            CardDemoValidator.validateDate(request.getExpirationDate(), "Expiration Date");
            account.setExpirationDate(request.getExpirationDate());
        }
        if (request.getReissueDate() != null) {
            CardDemoValidator.validateDate(request.getReissueDate(), "Reissue Date");
            account.setReissueDate(request.getReissueDate());
        }
        if (request.getCurrentCycleCredit() != null) {
            account.setCurrentCycleCredit(request.getCurrentCycleCredit());
        }
        if (request.getCurrentCycleDebit() != null) {
            account.setCurrentCycleDebit(request.getCurrentCycleDebit());
        }
        if (request.getAddressZip() != null) {
            account.setAddressZip(request.getAddressZip());
        }
        if (request.getGroupId() != null) {
            account.setGroupId(request.getGroupId());
        }

        Account savedAccount = accountRepository.save(account);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("account", savedAccount);
        result.put("message", "Account updated successfully");

        // Update customer if custId is provided - mirrors COBOL REWRITE CUST-REC
        if (request.getCustId() != null && !request.getCustId().isBlank()) {
            Customer customer = customerRepository.findById(request.getCustId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", "custId", request.getCustId()));

            updateCustomerFromRequest(customer, request);
            Customer savedCustomer = customerRepository.save(customer);
            result.put("customer", savedCustomer);
        }

        return result;
    }

    /**
     * Update customer fields from request - mirrors COACTUPC customer field handling.
     * Validates SSN, phone, DOB, and FICO score per COBOL rules.
     */
    private void updateCustomerFromRequest(Customer customer, AccountUpdateRequest request) {
        if (request.getCustFirstName() != null) {
            customer.setCustFirstName(request.getCustFirstName());
        }
        if (request.getCustMiddleName() != null) {
            customer.setCustMiddleName(request.getCustMiddleName());
        }
        if (request.getCustLastName() != null) {
            customer.setCustLastName(request.getCustLastName());
        }
        if (request.getCustAddrLine1() != null) {
            customer.setCustAddrLine1(request.getCustAddrLine1());
        }
        if (request.getCustAddrLine2() != null) {
            customer.setCustAddrLine2(request.getCustAddrLine2());
        }
        if (request.getCustAddrLine3() != null) {
            customer.setCustAddrLine3(request.getCustAddrLine3());
        }
        if (request.getCustAddrStateCd() != null) {
            customer.setCustAddrStateCd(request.getCustAddrStateCd());
        }
        if (request.getCustAddrCountryCd() != null) {
            customer.setCustAddrCountryCd(request.getCustAddrCountryCd());
        }
        if (request.getCustAddrZip() != null) {
            customer.setCustAddrZip(request.getCustAddrZip());
        }
        if (request.getCustPhoneNum1() != null) {
            CardDemoValidator.validateUsPhoneNumber(request.getCustPhoneNum1());
            customer.setCustPhoneNum1(request.getCustPhoneNum1());
        }
        if (request.getCustPhoneNum2() != null) {
            CardDemoValidator.validateUsPhoneNumber(request.getCustPhoneNum2());
            customer.setCustPhoneNum2(request.getCustPhoneNum2());
        }
        if (request.getCustSsn() != null) {
            CardDemoValidator.validateSsn(request.getCustSsn());
            customer.setCustSsn(request.getCustSsn());
        }
        if (request.getCustDob() != null) {
            CardDemoValidator.validateDate(request.getCustDob(), "Date of Birth");
            customer.setCustDob(request.getCustDob());
        }
        if (request.getCustGovtIssuedId() != null) {
            customer.setCustGovtIssuedId(request.getCustGovtIssuedId());
        }
        if (request.getCustEftAccountId() != null) {
            customer.setCustEftAccountId(request.getCustEftAccountId());
        }
        if (request.getCustFicoCreditScore() != null) {
            CardDemoValidator.validateFicoScore(request.getCustFicoCreditScore());
            customer.setCustFicoCreditScore(request.getCustFicoCreditScore());
        }
    }

    /**
     * Get account by ID.
     */
    public Account getAccount(String acctId) {
        CardDemoValidator.validateAccountId(acctId);
        return accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "acctId", acctId));
    }
}
