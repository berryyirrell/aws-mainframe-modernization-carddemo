package com.cardemo.service;

import com.cardemo.dto.BillPaymentRequest;
import com.cardemo.exception.ResourceNotFoundException;
import com.cardemo.exception.ValidationException;
import com.cardemo.model.Account;
import com.cardemo.model.Transaction;
import com.cardemo.repository.AccountRepository;
import com.cardemo.repository.TransactionRepository;
import com.cardemo.validation.CardDemoValidator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bill Payment service - maps to COBIL00C.
 * Preserves COBOL business logic for bill payment processing.
 * COBOL flow:
 * 1. Validate account ID
 * 2. Read account record
 * 3. Display current balance
 * 4. Confirm payment
 * 5. Process payment as credit transaction
 * 6. Update account balance
 */
@Service
public class BillPaymentService {

    private static final String BILL_PAYMENT_TRAN_TYPE = "04";
    private static final int BILL_PAYMENT_TRAN_CAT = 1;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd-HH.mm.ss.SSSSSS");

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public BillPaymentService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Get bill payment details for an account - mirrors COBIL00C initial display.
     * COBOL logic:
     * 1. Validate acctId
     * 2. READ ACCTFILE using acctId
     * 3. Display current balance and payment amount
     */
    public Map<String, Object> getBillPaymentDetails(String acctId) {
        CardDemoValidator.validateAccountId(acctId);

        Account account = accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account", "acctId", acctId));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("acctId", acctId);
        result.put("currentBalance", account.getCurrentBalance());
        result.put("activeStatus", account.getActiveStatus());
        return result;
    }

    /**
     * Process bill payment - mirrors COBIL00C PROCESS-ENTER-KEY.
     * COBOL logic:
     * 1. Validate acctId
     * 2. READ ACCTFILE using acctId
     * 3. If not confirmed, return preview
     * 4. If confirmed, create payment transaction
     * 5. Update account balance (reduce balance by current balance amount)
     * 6. Reset cycle debit/credit
     */
    @Transactional
    public Map<String, Object> processBillPayment(BillPaymentRequest request) {
        CardDemoValidator.validateAccountId(request.getAcctId());

        Account account = accountRepository.findById(request.getAcctId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", "acctId", request.getAcctId()));

        if (!"Y".equals(account.getActiveStatus())) {
            throw new ValidationException("Account is not active");
        }

        BigDecimal currentBalance = account.getCurrentBalance() != null
                ? account.getCurrentBalance() : BigDecimal.ZERO;

        if (currentBalance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("No balance to pay");
        }

        Map<String, Object> result = new LinkedHashMap<>();

        // If not confirmed, return preview - mirrors COBOL CONFIRM-ACTION
        if (!request.isConfirmed()) {
            result.put("status", "PENDING_CONFIRMATION");
            result.put("message", "Confirm bill payment");
            result.put("acctId", request.getAcctId());
            result.put("paymentAmount", currentBalance);
            return result;
        }

        // Generate next transaction ID
        String nextTranId = generateNextTransactionId();

        // Create payment transaction - mirrors COBOL WRITE TRAN-REC
        Transaction transaction = new Transaction();
        transaction.setTranId(nextTranId);
        transaction.setTranTypeCd(BILL_PAYMENT_TRAN_TYPE);
        transaction.setTranCatCd(BILL_PAYMENT_TRAN_CAT);
        transaction.setTranSource("BILL-PAY");
        transaction.setTranDesc("BILL PAYMENT");
        transaction.setTranAmt(currentBalance);

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        transaction.setTranOrigTs(timestamp);
        transaction.setTranProcTs(timestamp);

        Transaction savedTransaction = transactionRepository.save(transaction);

        // Update account balance - payment reduces balance to zero
        // Mirrors COBOL bill payment balance update
        account.setCurrentBalance(BigDecimal.ZERO);
        account.setCurrentCycleCredit(
                (account.getCurrentCycleCredit() != null ? account.getCurrentCycleCredit() : BigDecimal.ZERO)
                        .add(currentBalance));
        accountRepository.save(account);

        result.put("status", "SUCCESS");
        result.put("message", "Bill payment processed successfully");
        result.put("transaction", savedTransaction);
        result.put("previousBalance", currentBalance);
        result.put("newBalance", BigDecimal.ZERO);
        return result;
    }

    private String generateNextTransactionId() {
        Optional<Transaction> lastTransaction = transactionRepository.findFirstByOrderByTranIdDesc();
        if (lastTransaction.isPresent()) {
            try {
                long lastId = Long.parseLong(lastTransaction.get().getTranId().trim());
                return String.format("%016d", lastId + 1);
            } catch (NumberFormatException e) {
                return "0000000000000001";
            }
        }
        return "0000000000000001";
    }
}
